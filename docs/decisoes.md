# Decisões de projeto

## Banco de dados

**Um banco e um usuário por serviço.** Cada usuário só enxerga o banco do próprio serviço, então o próprio MariaDB impede o acesso cruzado.

**Privilégios mínimos.** A aplicação só pode ler e gravar dados (`SELECT`, `INSERT`, `UPDATE`, `DELETE`). As tabelas são criadas pelos scripts, com o `root`. Em troca, o Hibernate não pode criar nem alterar tabelas.

**Referências entre serviços sem chave estrangeira.** `matriculas` guarda `plano_id` e `modalidade_id`, que pertencem ao outro banco. Quem garante que eles existem é a chamada ao `planos-service`. Também guardamos uma cópia do nome do plano e da modalidade, para consultar matrículas mesmo com o `planos-service` fora do ar. Em troca, o nome copiado não acompanha alterações posteriores.

**Regras importantes também no banco.** Restrições `CHECK` impedem, por exemplo, que `vagas_ocupadas` passe do limite. A aplicação valida antes, e o banco é a última barreira.

**"Vencida" é calculado, não gravado.** Uma mensalidade vencida é a que está `PENDENTE` com vencimento no passado. O mesmo vale para a matrícula fora do prazo. Assim, nenhuma rotina precisa atualizar status todos os dias. Em troca, a matrícula fora do prazo continua `ATIVA` e ocupa a vaga até ser renovada ou cancelada.

**Datas relativas na carga inicial.** As datas partem do dia em que o script é executado, para os cenários de teste não envelhecerem. Para atualizá-las depois, use `reset-db.sql`.

**Carga com `source`, e não `Get-Content | mysql`.** O manual usa `Get-Content`, mas no Windows PowerShell 5.1 isso pode corromper os acentos.

## Service Discovery

**Autopreservação do Eureka desligada.** Ligada, ela mantém no registro instâncias que pararam de responder, para proteger o sistema de falhas de rede. Em um laboratório com poucas instâncias, isso atrapalha a demonstração de queda de um serviço. Em produção, deve ficar ligada.

**Registro atualizado a cada 5 segundos.** Reduzimos os intervalos de remoção de instâncias expiradas e de atualização do cache do Eureka, para que entradas e saídas apareçam rápido. Em troca, o servidor trabalha um pouco mais, o que não pesa nesta escala.

## planos-service

**Reserva de vaga em um único `UPDATE`.** Ler as vagas, conferir e depois gravar permitiria que dois pedidos simultâneos ocupassem a mesma vaga, principalmente com duas instâncias. Por isso, a verificação e a gravação acontecem no mesmo comando: `UPDATE ... WHERE vagas_ocupadas < limite_vagas`. Se nenhuma linha mudar, não havia vaga.

**Editar a modalidade não altera as vagas ocupadas.** Essa coluna só muda ao reservar ou liberar uma vaga. Ao editar, a linha fica bloqueada até o fim da operação, para que o novo limite seja comparado com o número real de vagas ocupadas. Em troca, reservas na mesma modalidade esperam alguns instantes.

**Conflito entre edições simultâneas responde 409.** As versões recentes do MariaDB recusam gravar um registro que mudou depois de ser lido. Nos planos e instrutores, editados raramente, devolvemos 409 e quem chamou decide se tenta de novo.

**Erros padronizados com `ProblemDetail`.** Usamos 400 para entrada inválida, 404 para registro inexistente, 409 para conflito de dados e 422 para regra de negócio.

**O Hibernate só valida as tabelas.** Com `ddl-auto=validate`, o serviço não sobe se as tabelas estiverem diferentes das entidades. O erro aparece logo, e não na primeira requisição.

**Excluir um plano não verifica matrículas.** O `planos-service` não conhece o outro banco. As matrículas existentes continuam válidas, pois guardam o nome do plano, mas não podem ser renovadas. Para tirar um plano de venda, o ideal é desativá-lo.

## matriculas-service

**Compensação em vez de transação única.** A matrícula e a vaga ficam em bancos diferentes, e uma transação não cobre os dois. Ao matricular, reservamos a vaga e depois gravamos. Se a gravação falhar, o serviço chama o `planos-service` para devolver a vaga. Se a devolução também falhar, o log registra qual modalidade precisa de correção manual.

**Cancelar exige o `planos-service` no ar.** O cancelamento é gravado e, por último, a vaga é devolvida. Se a devolução falhar, o cancelamento é desfeito e a resposta é 503. A alternativa seria cancelar e devolver a vaga depois, por uma fila, o que é mais complexo do que este projeto pede.

**Limitação conhecida: resposta perdida.** Se o `planos-service` reservar ou liberar a vaga e a resposta se perder no caminho, o `matriculas-service` considera que a operação falhou. Nesse caso raro, a contagem de vagas fica diferente da real. Resolver isso exigiria um identificador único por operação.

**Cancelar não apaga.** `DELETE /matriculas/{id}` muda o status para `CANCELADA` e cancela as mensalidades pendentes, inclusive as vencidas. O histórico de pagamentos e check-ins é mantido.

**Bloqueio da matrícula ao alterar.** Alterações na mesma matrícula acontecem uma por vez. Sem isso, dois cancelamentos simultâneos devolveriam a vaga duas vezes.

**O plano não muda na edição.** As mensalidades já foram geradas com o valor do plano. A edição permite corrigir o código do aluno e trocar de modalidade.

**Renovação.** Dentro do prazo, o novo período começa no fim do atual. Fora do prazo, começa hoje. O valor é o atual do plano, e a numeração das parcelas continua.

**503 quando o `planos-service` não responde.** É diferente de 404 e 422, em que ele respondeu e recusou. Assim, quem chama sabe se vale a pena tentar mais tarde.

## Resiliência

**Cenário: `planos-service` lento ou fora do ar.** Matricular, renovar, cancelar e trocar de modalidade são negados com 503, porque dependem dele. Check-in, pagamentos e consultas continuam, pois usam só dados locais.

**O fallback nega, não inventa.** Devolver um plano fictício poderia criar uma matrícula sem validação. Negar é mais seguro, e a mensagem diz que a operação não foi realizada.

**O que cada proteção faz:**

| Proteção | Configuração | Motivo |
|---|---|---|
| Timeout HTTP | 2 s para conectar e 2 s para responder | Não esperar para sempre por um serviço lento |
| Retry | 3 tentativas, com espera de 300 ms e 600 ms | Contornar falhas passageiras, inclusive usando a outra instância |
| Circuit Breaker | Abre com 70% de falhas nas últimas 10 chamadas (mínimo de 5) e espera 15 s | Parar de insistir em um serviço fora do ar e responder na hora |
| Bulkhead | 5 chamadas simultâneas, com espera de 500 ms | Impedir que um `planos-service` lento consuma as conexões do banco |

**Retry só na consulta do plano.** Reservar ou liberar vaga não é repetido: se apenas a resposta se perdeu, repetir mudaria a contagem duas vezes. Em troca, logo após a queda de uma instância, parte das matrículas pode receber 503 até o Eureka removê-la, em cerca de 20 segundos.

**Fallback na anotação mais externa.** O Resilience4j aplica Retry por fora do Circuit Breaker. Com o fallback no Circuit Breaker, a primeira falha já teria resposta, e o Retry nunca tentaria de novo.

**Limite de 70%, e não 50%.** Com uma das duas instâncias fora, o round-robin faz metade das chamadas falhar. No teste com 50%, isso abria o circuito e derrubava a operação, mesmo com uma instância saudável. Com 70%, o circuito só abre quando o problema é geral.

**404 e 422 não contam como falha.** Nesses casos, o `planos-service` está funcionando e apenas recusou o pedido.

**Consultas remotas fora da transação.** Ao matricular e renovar, o plano é consultado antes de abrir a transação. Assim, novas tentativas não prendem conexões do banco, e o check-in continua respondendo.

**`resilience4j-spring-boot4` em vez de `spring-boot3`.** O manual usa o módulo do Spring Boot 3. Testamos os dois: ambos interceptam as chamadas, mas só o do Spring Boot 4 mostra o estado do circuito no `/actuator/health`. Ele só existe a partir da versão 2.4.0, por isso todos os módulos do Resilience4j usam essa versão.

## api-gateway

**Rotas `lb://`, sem host e porta.** O gateway encontra as instâncias pelo Eureka e alterna entre elas. Uma instância nova entra no balanceamento sem mudar a configuração.

**Reservar e liberar vaga não passam pelo gateway.** São operações internas do `matriculas-service`. Expostas, qualquer pessoa poderia mudar as vagas sem existir uma matrícula. O gateway responde 404 para essas rotas.

**Novas tentativas conforme o risco.** Consultas se repetem em qualquer falha de conexão. Operações que alteram dados só se repetem se a conexão foi recusada, pois nesse caso nada chegou ao serviço. Assim, a queda de uma instância não aparece para o usuário, e nenhuma operação é executada duas vezes.

**Erros de conexão viram 503.** Quando um serviço cai, as conexões abertas com ele também caem. O Spring interpretava isso como desistência do cliente e respondia 500 sem corpo. O filtro `FalhaConexaoFilter` corrige esse caso.

**Limite de resposta de 15 segundos.** É maior que o tempo que o `matriculas-service` pode gastar com as próprias tentativas (cerca de 9 segundos). Com um limite menor, o gateway desistiria de operações ainda em andamento.

**CORS só para `localhost`.** Permite usar o Swagger de cada serviço chamando o gateway, sem liberar outros sites.

**Limitação: sem autenticação.** O enunciado não pede login, e qualquer pessoa com acesso à máquina pode usar a API. Em um sistema real, o gateway seria o lugar para exigir autenticação.

## Biblioteca comum

**O que foi para `libs/kratos-comum`:** as exceções e o `GlobalExceptionHandler`, que eram praticamente iguais nos dois serviços. Com um só lugar, os dois respondem erros sempre no mesmo formato.

**O que continua em cada serviço, de propósito:**

- **DTOs de plano e modalidade.** O `matriculas-service` declara só os campos que usa. Compartilhar a classe obrigaria os dois a mudar e publicar juntos.
- **`OpenApiConfig`.** É parecido, mas descreve cada serviço, com título e porta próprios.
- **`application.properties`.** Algumas linhas se repetem, mas manter a configuração visível em cada serviço facilita entender e ajustar.

**A regra:** a biblioteca só recebe código técnico, nunca regra de negócio ou entidade. Caso contrário, os serviços deixariam de ser independentes.

**O custo:** a biblioteca precisa ser instalada com `mvn install` antes de compilar os serviços, e uma mudança nela exige recompilar os dois. O gateway não a usa, porque é reativo (WebFlux) e trata erros de outra forma.
