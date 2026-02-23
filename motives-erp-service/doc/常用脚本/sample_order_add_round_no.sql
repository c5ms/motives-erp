-- 打样单增加打样轮次字段 (MySQL)
ALTER TABLE sample_order ADD COLUMN round_no VARCHAR(50) NULL;
