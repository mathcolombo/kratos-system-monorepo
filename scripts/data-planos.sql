-- Carga inicial do planos-service. INSERT IGNORE: repetir não duplica nem altera dados.
SET NAMES utf8mb4;
USE db_planos;

-- O plano 5 está inativo, para testar a recusa de matrícula e de renovação
INSERT IGNORE INTO planos (id, nome, valor_mensal, duracao_meses, ativo) VALUES
(1, 'Mensal', 129.90, 1, TRUE),
(2, 'Trimestral', 119.90, 3, TRUE),
(3, 'Semestral', 109.90, 6, TRUE),
(4, 'Anual', 89.90, 12, TRUE),
(5, 'Promocional Antigo', 59.90, 12, FALSE);

INSERT IGNORE INTO instrutores (id, nome, cref, especialidade) VALUES
(1, 'Marina Duarte', '000001-G/SP', 'Musculação'),
(2, 'Rafael Nunes', '000002-G/SP', 'Ciclismo indoor'),
(3, 'Beatriz Campos', '000003-G/SP', 'Pilates'),
(4, 'Thiago Moreira', '000004-G/SP', 'Lutas'),
(5, 'Juliana Prado', '000005-G/SP', 'Treinamento funcional');

-- vagas_ocupadas corresponde às matrículas ATIVAS de data-matriculas.sql.
-- Pilates está lotada, para testar a recusa por falta de vaga.
INSERT IGNORE INTO modalidades (id, nome, limite_vagas, vagas_ocupadas, instrutor_id) VALUES
(1, 'Musculação', 50, 3, 1),
(2, 'Spinning', 20, 1, 2),
(3, 'Pilates', 2, 2, 3),
(4, 'Boxe', 15, 0, 4),
(5, 'Treino Funcional', 25, 0, 5);
