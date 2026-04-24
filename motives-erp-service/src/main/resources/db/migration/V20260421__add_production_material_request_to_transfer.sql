-- 物料调拨库存管理：新增产线物料需求关联字段
-- 场景：调拨单确认时关联 ProductionMaterialRequest

ALTER TABLE material_transfer_schedule
ADD COLUMN production_material_request_id BIGINT NULL COMMENT '产线物料需求ID：调拨单确认时关联';

ALTER TABLE material_transfer_schedule
ADD CONSTRAINT fk_material_transfer_production_request
FOREIGN KEY (production_material_request_id) REFERENCES production_material_request(id);