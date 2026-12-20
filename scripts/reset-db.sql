-- APAGA todos os dados dos dois bancos e refaz tabelas e carga inicial.
-- Executar como root, a partir da raiz do projeto, depois de init-db.sql.
SET NAMES utf8mb4;

-- As tabelas filhas vêm antes, por causa das chaves estrangeiras
DROP TABLE IF EXISTS db_matriculas.check_ins;
DROP TABLE IF EXISTS db_matriculas.mensalidades;
DROP TABLE IF EXISTS db_matriculas.matriculas;
DROP TABLE IF EXISTS db_planos.modalidades;
DROP TABLE IF EXISTS db_planos.instrutores;
DROP TABLE IF EXISTS db_planos.planos;

source scripts/schema-planos.sql
source scripts/schema-matriculas.sql
source scripts/data-planos.sql
source scripts/data-matriculas.sql
