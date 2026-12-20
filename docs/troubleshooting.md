# Troubleshooting

## Problemas encontrados no Windows

TODO: evidência do aluno. Registrar pelo menos três problemas reais, encontrados ao executar o projeto no Windows, neste formato:

| Sintoma | Causa | Solução |
|---|---|---|
| TODO | TODO | TODO |
| TODO | TODO | TODO |
| TODO | TODO | TODO |

## Problemas encontrados no desenvolvimento (Linux)

| Sintoma | Causa | Solução |
|---|---|---|
| Editar a mesma modalidade ao mesmo tempo respondia 500, com `Record has changed since last read` no log | Versões recentes do MariaDB recusam gravar uma linha que mudou depois de lida (`innodb_snapshot_isolation`) | Bloquear a linha antes de editar modalidades e responder 409 nos outros casos |
| Com uma das duas instâncias fora, todas as matrículas eram negadas | O limite do Circuit Breaker era 50%, a mesma taxa de falhas causada pelo round-robin | Limite de 70% |
| Logo após a queda de um serviço, o gateway respondia 500 sem corpo, com `Connection reset by peer` no log | O Spring tratava a conexão derrubada como desistência do cliente | Filtro `FalhaConexaoFilter`, que responde 503 |
| "Matrículas" aparecia como "MatrÃ­culas" no menu do Swagger | O Spring lê arquivos `.properties` em ISO-8859-1 | Escrever o acento como código Unicode (`\u00ed`) |
| O estado do circuito não aparecia no `/actuator/health` | O módulo `resilience4j-spring-boot3` não integra essa parte com o Spring Boot 4 | Usar `resilience4j-spring-boot4` |

## Erros comuns ao executar

| Sintoma | O que conferir |
|---|---|
| `Could not find artifact br.edu.pos.kratos:kratos-comum` | A biblioteca precisa ser instalada antes dos serviços. Veja o passo 4.2 do README. |
| Serviço não sobe, com `Schema validation` no log | Os scripts `schema-*.sql` não foram executados |
| Serviço não sobe, com `Access denied for user` no log | O script `init-db.sql` não foi executado |
| 503 no gateway logo depois de subir | Aguarde alguns segundos, até o gateway encontrar as instâncias no Eureka |
