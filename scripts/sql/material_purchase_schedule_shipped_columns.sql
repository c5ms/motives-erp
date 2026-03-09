-- 采购计划出运统计字段：采购跟踪页「到料情况」列展示「出运：xxx」用
-- MySQL；执行前请备份；若使用 Hibernate 自动 DDL 可跳过

ALTER TABLE material_purchase_schedule
  ADD COLUMN shipped_qty DECIMAL(18, 8) DEFAULT 0 COMMENT '已出运数量（根据物料出运单汇总）',
  ADD COLUMN is_shipped TINYINT(1) DEFAULT 0 COMMENT '是否已出运完成';
