# Kratos System

Sistema de academia em microsserviços. Tema 5 do trabalho `262.pos.prj.app1`: **Academia e planos de treino**.

## 1. Integrantes

- Matheus Colombo da Cruz
- Carlos Eduardo Ferreira Santos

## 2. Resumo do sistema

O sistema controla os planos e as modalidades de uma academia, as matrículas dos alunos, os check-ins e as mensalidades. Para matricular, o `matriculas-service` consulta o `planos-service`, que informa se o plano está ativo e se a modalidade tem vaga.

| Serviço | Porta | Responsabilidade |
|---|---|---|
| `eureka-server` | 8761 | Registro e descoberta dos serviços |
| `api-gateway` | 8080 | Entrada única da API e Swagger agregado |
| `planos-service` | 8081 e 8091 | Planos, modalidades e instrutores (banco `db_planos`) |
| `matriculas-service` | 8082 | Matrículas, check-ins e mensalidades (banco `db_matriculas`) |

Cada serviço de domínio acessa somente o próprio banco. A pasta `libs/kratos-comum` é uma biblioteca com o tratamento de erros dos dois serviços; não é executada sozinha.

## 3. Pré-requisitos

- Windows com PowerShell
- Java 21
- Maven 3.9 ou superior
- MariaDB instalado localmente, na porta 3306 (TODO: versão testada no Windows)

## 4. Passo a passo de execução

Execute todos os comandos no PowerShell, a partir da pasta raiz do projeto.

### 4.1 Criar os bancos

Cada comando pede a senha do `root` definida na instalação do MariaDB. Execute nesta ordem:

```powershell
mariadb -u root -p --default-character-set=utf8mb4 -e "source scripts/init-db.sql"
mariadb -u root -p --default-character-set=utf8mb4 -e "source scripts/schema-planos.sql"
mariadb -u root -p --default-character-set=utf8mb4 -e "source scripts/schema-matriculas.sql"
mariadb -u root -p --default-character-set=utf8mb4 -e "source scripts/data-planos.sql"
mariadb -u root -p --default-character-set=utf8mb4 -e "source scripts/data-matriculas.sql"
```

Se o comando `mariadb` não for reconhecido, adicione ao `Path` a pasta `bin` da instalação do MariaDB.

Os scripts podem ser repetidos sem duplicar dados. Para **apagar tudo** e voltar ao estado inicial:

```powershell
mariadb -u root -p --default-character-set=utf8mb4 -e "source scripts/reset-db.sql"
```

Os usuários de aplicação são `user_planos` (senha `senha_planos_123`) e `user_matriculas` (senha `senha_matriculas_123`). São senhas de laboratório, para uso somente local.

### 4.2 Compilar

A biblioteca vem primeiro, porque os serviços dependem dela:

```powershell
mvn -f libs/kratos-comum/pom.xml clean install
mvn -f eureka-server/pom.xml clean package
mvn -f planos-service/pom.xml clean package
mvn -f matriculas-service/pom.xml clean package
mvn -f api-gateway/pom.xml clean package
```

### 4.3 Subir

TODO: `start-all.ps1`, que compila e sobe tudo na ordem correta.

Para subir manualmente, abra um terminal para cada comando, nesta ordem, e espere cada serviço iniciar:

```powershell
java -jar eureka-server/target/eureka-server-1.0.0.jar
java -jar planos-service/target/planos-service-1.0.0.jar
java -jar planos-service/target/planos-service-1.0.0.jar --server.port=8091
java -jar matriculas-service/target/matriculas-service-1.0.0.jar
java -jar api-gateway/target/api-gateway-1.0.0.jar
```

Depois que o gateway subir, aguarde alguns segundos até ele encontrar os serviços no Eureka.

Se o MariaDB usar outra porta, defina-a antes nos terminais dos serviços: `$env:DB_PORT = "3307"`.

### 4.4 Testar

TODO: `test-api.ps1`.

Um teste rápido, que deve alternar entre as instâncias 8081 e 8091:

```powershell
1..4 | ForEach-Object { (Invoke-RestMethod http://localhost:8080/api/planos/1).instanciaOrigem }
```

### 4.5 Parar

TODO: `stop-all.ps1`. Se subiu manualmente, use `Ctrl + C` em cada terminal.

## 5. Como acessar

- Painel do Eureka: <http://localhost:8761>
- Swagger agregado: <http://localhost:8080/swagger-ui.html> (escolha o serviço no canto superior direito)

Endpoints principais, sempre pelo gateway, em `http://localhost:8080/api`:

| Método | Rota | Descrição |
|---|---|---|
| GET | `/planos`, `/modalidades`, `/instrutores` | Consultar o catálogo |
| POST | `/matriculas` | Matricular um aluno |
| POST | `/matriculas/{id}/renovar` | Renovar uma matrícula |
| DELETE | `/matriculas/{id}` | Cancelar uma matrícula |
| POST | `/matriculas/{id}/check-ins` | Registrar um check-in |
| GET | `/matriculas/{id}/mensalidades` | Listar as mensalidades |
| PATCH | `/matriculas/{id}/mensalidades/{mensalidadeId}/pagar` | Pagar uma mensalidade |
| GET | `/matriculas/consultar-plano/{planoId}` | Observar o balanceamento e o Circuit Breaker |

## 6. Documentação

Tudo está na pasta [docs](docs/):

- [Arquitetura](docs/arquitetura.md): diagrama, fronteiras de serviço, fluxo de matrícula e todos os endpoints
- [Modelo de dados](docs/modelo-dados.md): diagrama ER de cada banco
- [Decisões de projeto](docs/decisoes.md): o que escolhemos e por quê
- [Experimento de caos](docs/experimento-caos.md): o que acontece quando o `planos-service` cai
- [Troubleshooting](docs/troubleshooting.md): problemas encontrados e soluções
- [Divisão de tarefas](docs/divisao-tarefas.md)
- [Evidências](docs/evidencias/): prints e saídas dos testes

## 7. Limitações conhecidas e melhorias futuras

**Limitações**

- Não há autenticação. Qualquer pessoa com acesso à máquina pode usar a API.
- Se a resposta de uma reserva ou liberação de vaga se perder na rede, a contagem de vagas pode ficar diferente da real.
- Cancelar uma matrícula exige o `planos-service` no ar, para devolver a vaga.
- Uma matrícula fora do prazo continua ocupando a vaga até ser renovada ou cancelada.
- O aluno é identificado só por um código, sem cadastro próprio.

**Melhorias futuras**

- Autenticação no gateway.
- Identificador único por operação, para repetir reservas de vaga com segurança.
- Fila de mensagens para devolver vagas, o que permitiria cancelar com o `planos-service` fora do ar.
- Serviço de alunos e logs com correlação entre os serviços.
