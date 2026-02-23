-- 打样报产简化：SampleProductionReportItem 改为 SampleProductionReport
-- 一个 report = 某时间做出了多少件 + 备注，无明细

-- 若存在旧表 sample_production_report_item 可删除（数据需先迁移到 sample_production_report 若需保留）
-- DROP TABLE IF EXISTS sample_production_report_item;

-- 新增 sample_production_schedule.produced_quantity 列
ALTER TABLE sample_production_schedule ADD COLUMN produced_quantity INT DEFAULT 0;

-- 同步已生产数：根据 sample_production_report 汇总更新 sample_production_schedule 和 sample_order
UPDATE sample_production_schedule s
SET s.produced_quantity = COALESCE((
  SELECT SUM(r.quantity)
  FROM sample_production_report r
  WHERE r.sample_production_schedule_id = s.id AND r.quantity IS NOT NULL
), 0);

UPDATE sample_order o
SET o.produced_quantity = COALESCE((
  SELECT s.produced_quantity
  FROM sample_production_schedule s
  WHERE s.sample_order_id = o.id
), 0);
