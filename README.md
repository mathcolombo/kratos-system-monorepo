# Kratos System

Sistema de academia em microsserviços. Tema 5 do trabalho `262.pos.prj.app1`: **Academia e planos de treino**.

> Projeto em construção. Os trechos marcados com `TODO` serão preenchidos conforme cada parte ficar pronta.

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

Cada serviço de domínio acessa somente o próprio banco.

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

### 4.2 Compilar, subir, testar e parar

TODO.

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

A documentação fica na pasta [docs](docs/). Já disponível: [decisões de projeto](docs/decisoes.md).

## 7. Limitações conhecidas e melhorias futuras

TODO.
