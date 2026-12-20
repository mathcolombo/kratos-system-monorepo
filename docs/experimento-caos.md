# Experimento de caos

**Pergunta:** o que acontece com a academia quando o `planos-service` sai do ar?

**Resposta esperada:** operações que dependem dele são negadas com segurança (503), e o check-in continua funcionando.

## Como repetir

Com todos os serviços no ar, execute no PowerShell:

```powershell
# 1. Situação normal: circuito CLOSED
curl.exe http://localhost:8080/api/matriculas/consultar-plano/1
curl.exe http://localhost:8082/actuator/circuitbreakers

# 2. Derrubar uma instância: as consultas continuam
Stop-Process -Force -Id (Get-NetTCPConnection -LocalPort 8091 -State Listen).OwningProcess
1..6 | ForEach-Object { curl.exe -s http://localhost:8080/api/matriculas/consultar-plano/1; "" }

# 3. Derrubar a outra: 503, e o circuito passa para OPEN
Stop-Process -Force -Id (Get-NetTCPConnection -LocalPort 8081 -State Listen).OwningProcess
1..4 | ForEach-Object { curl.exe -s http://localhost:8080/api/matriculas/consultar-plano/1; "" }
curl.exe http://localhost:8082/actuator/circuitbreakers

# 4. O check-in continua funcionando
curl.exe -X POST http://localhost:8080/api/matriculas/1/check-ins
```

Depois, suba o `planos-service` de novo e aguarde cerca de 20 segundos. O circuito passa por `HALF_OPEN` e volta a `CLOSED` quando as chamadas de teste funcionam.

O log do `matriculas-service` mostra cada passo em linhas que começam com `Retry:`, `Circuit Breaker:` e `Fallback:`.

## Resultado no desenvolvimento (Linux)

Os processos foram encerrados à força, sem aviso ao Eureka.

| O que foi feito | O que aconteceu |
|---|---|
| Derrubar 1 de 2 instâncias | 12 de 12 consultas com sucesso. O Retry usou a outra instância, com cerca de 0,3 s a mais. O circuito continuou `CLOSED`. |
| Esperar o Eureka | Instância removida do registro em cerca de 20 s |
| Derrubar as duas e matricular | 503. A primeira resposta levou 0,96 s, por causa das tentativas. Na segunda, o circuito abriu, e as seguintes levaram cerca de 5 ms. |
| Fazer check-in com as duas fora | 201, normalmente |
| Subir o `planos-service` | Circuito fechado e matrícula funcionando cerca de 9 s depois de o serviço responder |
| Congelar o processo e enviar 25 matrículas simultâneas | Todas negadas com 503. O Bulkhead recusou o excesso, e o check-in respondeu em cerca de 20 ms. |

Linhas do log ao derrubar o serviço:

```text
15:47:30.493 Retry: tentativa 2 falhou (ResourceAccessException); nova tentativa em 600 ms
15:47:31.100 Fallback: planos-service indisponível (ResourceAccessException)
15:47:31.129 Circuit Breaker: State transition from CLOSED to OPEN
15:47:31.431 Fallback: planos-service indisponível (CallNotPermittedException)
15:47:46.129 Circuit Breaker: State transition from OPEN to HALF_OPEN
15:47:47.256 Circuit Breaker: State transition from HALF_OPEN to CLOSED
```

## O que aprendemos

Na primeira execução, o circuito abria com 50% de falhas. Com uma das duas instâncias fora, o round-robin fazia exatamente metade das chamadas falhar, e o circuito abria mesmo havendo uma instância saudável. Com o limite em 70%, ele só abre quando o problema é geral.

## Resultado no Windows

TODO: evidência do aluno. Repetir os passos acima e salvar os prints ou saídas em `docs/evidencias/`.
