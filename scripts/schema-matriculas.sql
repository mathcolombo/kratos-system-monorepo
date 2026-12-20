-- Tabelas do matriculas-service
SET NAMES utf8mb4;
USE db_matriculas;

-- plano_id e modalidade_id apontam para o banco do planos-service,
-- por isso não têm chave estrangeira. Os nomes são uma cópia para consulta.
CREATE TABLE IF NOT EXISTS matriculas (
  id              BIGINT      NOT NULL AUTO_INCREMENT,
  codigo_aluno    VARCHAR(50) NOT NULL,
  plano_id        BIGINT      NOT NULL,
  nome_plano      VARCHAR(80) NOT NULL,
  modalidade_id   BIGINT      NOT NULL,
  nome_modalidade VARCHAR(80) NOT NULL,
  data_inicio     DATE        NOT NULL,
  data_fim        DATE        NOT NULL,
  status          VARCHAR(30) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_matriculas_aluno (codigo_aluno),
  CONSTRAINT ck_matriculas_periodo CHECK (data_fim > data_inicio),
  CONSTRAINT ck_matriculas_status CHECK (status IN ('ATIVA', 'CANCELADA'))
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS check_ins (
  id           BIGINT      NOT NULL AUTO_INCREMENT,
  matricula_id BIGINT      NOT NULL,
  data_hora    DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_check_ins_matricula_data (matricula_id, data_hora),
  CONSTRAINT fk_check_ins_matricula FOREIGN KEY (matricula_id) REFERENCES matriculas (id)
) ENGINE = InnoDB;

-- "Vencida" não é um status: é uma mensalidade PENDENTE com vencimento no passado
CREATE TABLE IF NOT EXISTS mensalidades (
  id              BIGINT         NOT NULL AUTO_INCREMENT,
  matricula_id    BIGINT         NOT NULL,
  numero_parcela  INT            NOT NULL,
  valor           DECIMAL(10, 2) NOT NULL,
  data_vencimento DATE           NOT NULL,
  data_pagamento  DATE           NULL,
  status          VARCHAR(30)    NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_mensalidades_parcela (matricula_id, numero_parcela),
  CONSTRAINT fk_mensalidades_matricula FOREIGN KEY (matricula_id) REFERENCES matriculas (id),
  CONSTRAINT ck_mensalidades_parcela CHECK (numero_parcela >= 1),
  CONSTRAINT ck_mensalidades_valor CHECK (valor > 0),
  CONSTRAINT ck_mensalidades_status CHECK (status IN ('PENDENTE', 'PAGA', 'CANCELADA')),
  CONSTRAINT ck_mensalidades_pagamento CHECK ((status = 'PAGA') = (data_pagamento IS NOT NULL))
) ENGINE = InnoDB;
