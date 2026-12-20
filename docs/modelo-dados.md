# Modelo de dados

Cada serviço tem o próprio banco e o próprio usuário. As tabelas são criadas por `scripts/schema-planos.sql` e `scripts/schema-matriculas.sql`.

## db_planos

```mermaid
erDiagram
    instrutores ||--o{ modalidades : "é responsável por"

    planos {
        BIGINT id PK
        VARCHAR nome UK
        DECIMAL valor_mensal "maior que zero"
        INT duracao_meses "no mínimo 1"
        BOOLEAN ativo
    }
    instrutores {
        BIGINT id PK
        VARCHAR nome
        VARCHAR cref UK
        VARCHAR especialidade
    }
    modalidades {
        BIGINT id PK
        VARCHAR nome UK
        INT limite_vagas "no mínimo 1"
        INT vagas_ocupadas "de 0 até limite_vagas"
        BIGINT instrutor_id FK
    }
```

`planos` não se relaciona com `modalidades`: qualquer plano dá acesso a qualquer modalidade.

## db_matriculas

```mermaid
erDiagram
    matriculas ||--o{ check_ins : registra
    matriculas ||--|{ mensalidades : gera

    matriculas {
        BIGINT id PK
        VARCHAR codigo_aluno "com índice"
        BIGINT plano_id "ID em db_planos, sem FK"
        VARCHAR nome_plano "cópia do nome"
        BIGINT modalidade_id "ID em db_planos, sem FK"
        VARCHAR nome_modalidade "cópia do nome"
        DATE data_inicio
        DATE data_fim "depois de data_inicio"
        VARCHAR status "ATIVA ou CANCELADA"
    }
    check_ins {
        BIGINT id PK
        BIGINT matricula_id FK
        DATETIME data_hora
    }
    mensalidades {
        BIGINT id PK
        BIGINT matricula_id FK
        INT numero_parcela "única por matrícula"
        DECIMAL valor
        DATE data_vencimento
        DATE data_pagamento "só quando PAGA"
        VARCHAR status "PENDENTE, PAGA ou CANCELADA"
    }
```

## Ligação entre os bancos

`plano_id` e `modalidade_id` apontam para registros do outro serviço. Não há chave estrangeira, porque os bancos são independentes. Quem confere se eles existem é a chamada ao `planos-service`.

"Vencida" e "fora do prazo" não são status gravados. São calculados pelas datas.
