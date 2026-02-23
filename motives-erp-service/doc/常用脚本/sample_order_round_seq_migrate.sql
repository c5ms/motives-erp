-- 打样轮次与打样单结构迁移 (MySQL)
-- 1. sample_round 添加 round_seq，从 no 的 sub 部分回填
ALTER TABLE sample_round ADD COLUMN round_seq INT NULL;
UPDATE sample_round sr SET round_seq = CASE
  WHEN sr.no LIKE '%-%' THEN CAST(SUBSTRING_INDEX(sr.no, '-', -1) AS UNSIGNED)
  ELSE 1 END
WHERE round_seq IS NULL;
-- 2. sample_order 添加 total_round_count、active_round_count
ALTER TABLE sample_order ADD COLUMN total_round_count INT DEFAULT 0;
ALTER TABLE sample_order ADD COLUMN active_round_count INT DEFAULT 0;
UPDATE sample_order so SET total_round_count = (SELECT COUNT(*) FROM sample_round WHERE sample_order_id = so.id);
UPDATE sample_order so SET active_round_count = (
  SELECT COUNT(*) FROM sample_round WHERE sample_order_id = so.id AND status NOT IN ('COMPLETED', 'CANCELLED')
);
ALTER TABLE sample_order DROP COLUMN current_round_seq;
