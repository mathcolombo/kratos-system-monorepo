# Arquitetura

## Visão geral

```mermaid
flowchart TB
    cliente["Cliente<br/>navegador ou PowerShell"]
    gateway["api-gateway :8080<br/>rotas lb:// e Swagger agregado"]
    eureka["eureka-server :8761<br/>registro dos serviços"]
    planos1["planos-service :8081"]
    planos2["planos-service :8091"]
    matriculas["matriculas-service :8082<br/>Circuit Breaker, Retry e Bulkhead"]
    dbplanos[("db_planos")]
    dbmatriculas[("db_matriculas")]

    cliente -->|"HTTP /api/**"| gateway
    gateway -->|"lb://planos-service"| planos1
    gateway -->|"lb://planos-service"| planos2
    gateway -->|"lb://matriculas-service"| matriculas
    matriculas -->|"RestClient com @LoadBalanced"| planos1
    matriculas -->|"RestClient com @LoadBalanced"| planos2
    planos1 --> dbplanos
    planos2 --> dbplanos
    matriculas --> dbmatriculas
    planos1 -.->|registro| eureka
    planos2 -.->|registro| eureka
    matriculas -.->|"registro e descoberta"| eureka
    gateway -.->|"registro e descoberta"| eureka
```

As linhas contínuas são chamadas de negócio. As tracejadas são o registro e a consulta de endereços no Eureka.

| Componente | Porta | Responsabilidade |
|---|---|---|
| `eureka-server` | 8761 | Saber quais instâncias estão no ar e em que endereço |
| `api-gateway` | 8080 | Entrada única, roteamento, balanceamento e Swagger agregado |
| `planos-service` | 8081 e 8091 | Planos, modalidades com vagas e instrutores |
| `matriculas-service` | 8082 | Matrículas, check-ins e mensalidades |
| MariaDB | 3306 | Um banco por serviço: `db_planos` e `db_matriculas` |

A biblioteca `libs/kratos-comum` não é um serviço. Ela reúne as exceções e o tratamento de erros, e é incluída no `.jar` dos dois serviços de domínio.

## Fronteiras de serviço

**Catálogo (`planos-service`)** responde "o que a academia oferece". É dono dos planos, preços, modalidades, limites de vagas e instrutores. Não sabe quem são os alunos.

**Relacionamento com o aluno (`matriculas-service`)** responde "quem contratou o quê e se pode treinar". É dono das matrículas, dos check-ins e das mensalidades. Guarda apenas o ID e o nome do plano e da modalidade.

Motivos da divisão:

- **Ritmos diferentes de mudança:** o catálogo muda pouco; matrículas e check-ins acontecem o dia todo.
- **Cargas diferentes:** o catálogo é muito consultado, por isso é o serviço com duas instâncias.
- **Falhas isoladas:** com o catálogo fora do ar, quem já é aluno continua treinando.

As vagas ficam no catálogo porque o limite pertence à modalidade. Assim, quem conhece o limite também controla a ocupação, e nenhum serviço lê o banco do outro.

## Fluxo de uma matrícula

```mermaid
sequenceDiagram
    actor Cliente
    participant G as api-gateway
    participant M as matriculas-service
    participant P as planos-service
    participant DB as db_matriculas

    Cliente->>G: POST /api/matriculas
    G->>M: POST /matriculas
    M->>P: GET /planos/{id}
    P-->>M: plano ativo
    M->>P: PATCH /modalidades/{id}/reservar-vaga
    P-->>M: vaga reservada
    M->>DB: grava matrícula e mensalidades
    alt gravação concluída
        M-->>Cliente: 201 Created
    else falha ao gravar
        M->>P: PATCH /modalidades/{id}/liberar-vaga
        M-->>Cliente: 500, com a vaga devolvida
    end
```

Se o plano estiver inativo ou a modalidade lotada, a resposta é 422 e nada é gravado. Se o `planos-service` não responder, a resposta é 503.

## Endpoints

Todas as rotas usam o gateway: `http://localhost:8080/api`.

### planos-service

| Método | Rota | Descrição |
|---|---|---|
| GET | `/planos` | Listar planos |
| GET | `/planos/{id}` | Buscar um plano |
| POST | `/planos` | Criar um plano |
| PUT | `/planos/{id}` | Atualizar, ativar ou desativar um plano |
| DELETE | `/planos/{id}` | Excluir um plano |
| GET | `/modalidades` | Listar modalidades, com vagas disponíveis |
| GET | `/modalidades/{id}` | Buscar uma modalidade |
| POST | `/modalidades` | Criar uma modalidade |
| PUT | `/modalidades/{id}` | Atualizar uma modalidade |
| DELETE | `/modalidades/{id}` | Excluir uma modalidade sem alunos |
| GET | `/instrutores` | Listar instrutores |
| GET | `/instrutores/{id}` | Buscar um instrutor |
| POST | `/instrutores` | Criar um instrutor |
| PUT | `/instrutores/{id}` | Atualizar um instrutor |
| DELETE | `/instrutores/{id}` | Excluir um instrutor sem modalidades |

Duas rotas são internas, usadas só pelo `matriculas-service`, e o gateway responde 404 para elas: `PATCH /modalidades/{id}/reservar-vaga` e `PATCH /modalidades/{id}/liberar-vaga`.

### matriculas-service

| Método | Rota | Descrição |
|---|---|---|
| GET | `/matriculas` | Listar matrículas; aceita `?codigoAluno=` |
| GET | `/matriculas/{id}` | Buscar uma matrícula |
| POST | `/matriculas` | Matricular: valida o plano, reserva a vaga e gera as mensalidades |
| PUT | `/matriculas/{id}` | Corrigir o código do aluno ou trocar de modalidade |
| DELETE | `/matriculas/{id}` | Cancelar: devolve a vaga e cancela as mensalidades pendentes |
| POST | `/matriculas/{id}/renovar` | Renovar, se o plano ainda estiver ativo |
| GET | `/matriculas/{id}/check-ins` | Listar check-ins |
| POST | `/matriculas/{id}/check-ins` | Registrar check-in, se a matrícula estiver em dia |
| GET | `/matriculas/{id}/mensalidades` | Listar mensalidades |
| PATCH | `/matriculas/{id}/mensalidades/{mensalidadeId}/pagar` | Pagar uma mensalidade |
| GET | `/matriculas/consultar-plano/{planoId}` | Auxiliar, para observar o balanceamento e o Circuit Breaker |

### Respostas de erro

Todos os erros usam o mesmo formato (`ProblemDetail`):

| Código | Quando |
|---|---|
| 400 | Entrada inválida; o campo `erros` lista cada problema |
| 404 | Registro ou rota inexistente |
| 409 | Registro duplicado, em uso ou alterado por outra requisição |
| 422 | Regra de negócio violada |
| 503 | Serviço necessário fora do ar |
| 504 | Serviço lento demais para o gateway |
