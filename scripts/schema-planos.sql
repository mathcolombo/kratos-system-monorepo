-- Tabelas do planos-service
SET NAMES utf8mb4;
USE db_planos;

CREATE TABLE IF NOT EXISTS planos (
  id            BIGINT         NOT NULL AUTO_INCREMENT,
  nome          VARCHAR(80)    NOT NULL,
  valor_mensal  DECIMAL(10, 2) NOT NULL,
  duracao_meses INT            NOT NULL,
  ativo         BOOLEAN        NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_planos_nome (nome),
  CONSTRAINT ck_planos_valor CHECK (valor_mensal > 0),
  CONSTRAINT ck_planos_duracao CHECK (duracao_meses >= 1)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS instrutores (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  nome          VARCHAR(120) NOT NULL,
  cref          VARCHAR(20)  NOT NULL,
  especialidade VARCHAR(80)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_instrutores_cref (cref)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS modalidades (
  id             BIGINT      NOT NULL AUTO_INCREMENT,
  nome           VARCHAR(80) NOT NULL,
  limite_vagas   INT         NOT NULL,
  vagas_ocupadas INT         NOT NULL DEFAULT 0,
  instrutor_id   BIGINT      NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_modalidades_nome (nome),
  KEY idx_modalidades_instrutor (instrutor_id),
  CONSTRAINT fk_modalidades_instrutor FOREIGN KEY (instrutor_id) REFERENCES instrutores (id),
  CONSTRAINT ck_modalidades_limite CHECK (limite_vagas >= 1),
  -- Última barreira contra vender mais vagas do que o limite
  CONSTRAINT ck_modalidades_vagas CHECK (vagas_ocupadas BETWEEN 0 AND limite_vagas)
) ENGINE = InnoDB;
