-- Cria os bancos e os usuários de aplicação. Executar como root do MariaDB.
-- Pode ser executado de novo: os bancos são mantidos e os usuários, recriados.
SET NAMES utf8mb4;

-- Database per Service: cada serviço tem o próprio banco
CREATE DATABASE IF NOT EXISTS db_planos
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS db_matriculas
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- Senhas simples, somente para o laboratório local.
-- Cada usuário existe para 'localhost' e '%' porque o MariaDB escolhe a conta
-- pela origem da conexão, que varia conforme a instalação.
CREATE OR REPLACE USER 'user_planos'@'localhost' IDENTIFIED BY 'senha_planos_123';
CREATE OR REPLACE USER 'user_planos'@'%' IDENTIFIED BY 'senha_planos_123';
CREATE OR REPLACE USER 'user_matriculas'@'localhost' IDENTIFIED BY 'senha_matriculas_123';
CREATE OR REPLACE USER 'user_matriculas'@'%' IDENTIFIED BY 'senha_matriculas_123';

-- Privilégios mínimos: só ler e gravar dados, e só no banco do próprio serviço.
-- As tabelas são criadas pelos scripts schema-*.sql, não pela aplicação.
GRANT SELECT, INSERT, UPDATE, DELETE ON db_planos.* TO 'user_planos'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON db_planos.* TO 'user_planos'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON db_matriculas.* TO 'user_matriculas'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON db_matriculas.* TO 'user_matriculas'@'%';
