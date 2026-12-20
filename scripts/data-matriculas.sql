-- Carga inicial do matriculas-service. INSERT IGNORE: repetir não duplica nem altera dados.
-- As datas partem do dia da carga, para os cenários não envelhecerem.
-- Para voltar ao estado inicial, use reset-db.sql.
SET NAMES utf8mb4;
USE db_matriculas;

-- 1: em dia, check-in permitido
-- 2: com mensalidade vencida, check-in bloqueado
-- 3: em dia, check-in permitido
-- 4: fora do prazo com plano ativo, pode renovar
-- 5: fora do prazo com plano inativo, não pode renovar
-- 6: cancelada, com as mensalidades pendentes também canceladas
-- 7: em dia, ocupa a última vaga de Pilates
INSERT IGNORE INTO matriculas
  (id, codigo_aluno, plano_id, nome_plano, modalidade_id, nome_modalidade, data_inicio, data_fim, status) VALUES
(1, 'ALU-001', 4, 'Anual', 1, 'Musculação', CURDATE() - INTERVAL 3 MONTH, CURDATE() - INTERVAL 3 MONTH + INTERVAL 12 MONTH, 'ATIVA'),
(2, 'ALU-002', 3, 'Semestral', 2, 'Spinning', CURDATE() - INTERVAL 2 MONTH, CURDATE() - INTERVAL 2 MONTH + INTERVAL 6 MONTH, 'ATIVA'),
(3, 'ALU-003', 2, 'Trimestral', 3, 'Pilates', CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 10 DAY + INTERVAL 3 MONTH, 'ATIVA'),
(4, 'ALU-004', 1, 'Mensal', 1, 'Musculação', CURDATE() - INTERVAL 2 MONTH, CURDATE() - INTERVAL 2 MONTH + INTERVAL 1 MONTH, 'ATIVA'),
(5, 'ALU-005', 5, 'Promocional Antigo', 1, 'Musculação', CURDATE() - INTERVAL 13 MONTH, CURDATE() - INTERVAL 13 MONTH + INTERVAL 12 MONTH, 'ATIVA'),
(6, 'ALU-006', 2, 'Trimestral', 4, 'Boxe', CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 20 DAY + INTERVAL 3 MONTH, 'CANCELADA'),
(7, 'ALU-007', 1, 'Mensal', 3, 'Pilates', CURDATE() - INTERVAL 5 DAY, CURDATE() - INTERVAL 5 DAY + INTERVAL 1 MONTH, 'ATIVA');

-- Uma mensalidade por mês de plano, a partir da data de início da matrícula.
-- "carga" informa, por matrícula, o total de parcelas, o valor e quantas já foram pagas.
INSERT IGNORE INTO mensalidades
  (matricula_id, numero_parcela, valor, data_vencimento, data_pagamento, status)
WITH RECURSIVE parcelas (numero) AS (
  SELECT 1
  UNION ALL
  SELECT numero + 1 FROM parcelas WHERE numero < 12
),
carga (matricula_id, total, valor, pagas) AS (
  SELECT 1, 12, 89.90, 4
  UNION ALL SELECT 2, 6, 109.90, 1
  UNION ALL SELECT 3, 3, 119.90, 1
  UNION ALL SELECT 4, 1, 129.90, 1
  UNION ALL SELECT 5, 12, 59.90, 12
  UNION ALL SELECT 6, 3, 119.90, 1
  UNION ALL SELECT 7, 1, 129.90, 1
)
SELECT
  m.id,
  p.numero,
  c.valor,
  m.data_inicio + INTERVAL (p.numero - 1) MONTH,
  IF(p.numero <= c.pagas, m.data_inicio + INTERVAL (p.numero - 1) MONTH, NULL),
  CASE
    WHEN p.numero <= c.pagas THEN 'PAGA'
    WHEN m.status = 'CANCELADA' THEN 'CANCELADA'
    ELSE 'PENDENTE'
  END
FROM carga c
JOIN matriculas m ON m.id = c.matricula_id
JOIN parcelas p ON p.numero <= c.total
ORDER BY m.id, p.numero;

INSERT IGNORE INTO check_ins (id, matricula_id, data_hora) VALUES
(1, 1, CURDATE() - INTERVAL 7 DAY + INTERVAL 7 HOUR),
(2, 1, CURDATE() - INTERVAL 2 DAY + INTERVAL 7 HOUR),
(3, 2, CURDATE() - INTERVAL 40 DAY + INTERVAL 18 HOUR),
(4, 3, CURDATE() - INTERVAL 3 DAY + INTERVAL 9 HOUR),
(5, 4, CURDATE() - INTERVAL 45 DAY + INTERVAL 20 HOUR),
(6, 7, CURDATE() - INTERVAL 1 DAY + INTERVAL 10 HOUR);
