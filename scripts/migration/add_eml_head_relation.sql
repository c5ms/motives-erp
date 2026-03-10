-- 加贸手册关联迁移脚本
-- 日期：2026-03-09
-- 说明：为排产和走货计划添加加贸手册关联

-- 1. ProductionSchedule 表添加 eml_head_id 字段
ALTER TABLE production_schedule ADD COLUMN eml_head_id BIGINT COMMENT '加贸手册 ID';
ALTER TABLE production_schedule ADD CONSTRAINT fk_production_schedule_eml_head 
    FOREIGN KEY (eml_head_id) REFERENCES sas_npts_eml_head(id) ON DELETE SET NULL;

-- 2. BulkShipment 表添加 eml_head_id 字段
ALTER TABLE bulk_shipment ADD COLUMN eml_head_id BIGINT COMMENT '加贸手册 ID';
ALTER TABLE bulk_shipment ADD CONSTRAINT fk_bulk_shipment_eml_head 
    FOREIGN KEY (eml_head_id) REFERENCES sas_npts_eml_head(id) ON DELETE SET NULL;

-- 3. 为常用查询添加索引（可选，提升性能）
CREATE INDEX idx_production_schedule_eml_head ON production_schedule(eml_head_id);
CREATE INDEX idx_bulk_shipment_eml_head ON bulk_shipment(eml_head_id);
