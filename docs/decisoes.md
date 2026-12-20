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
