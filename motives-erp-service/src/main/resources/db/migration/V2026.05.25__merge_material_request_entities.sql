-- 合并物料需求实体：将 ProductionMaterialRequest 合并到 MaterialRequest
-- 执行日期：2026-05-25

-- ==================== Step 1: MaterialRequest 表新增字段 ====================

ALTER TABLE material_request
    ADD COLUMN production_schedule_id BIGINT NULL COMMENT '排产计划ID',
    ADD COLUMN factory_id BIGINT NULL COMMENT '工厂ID',
    ADD COLUMN production_demand_qty DECIMAL(19, 4) DEFAULT 0 COMMENT '生产需求量',
    ADD COLUMN purchase_demand_qty DECIMAL(19, 4) DEFAULT 0 COMMENT '采购分发需求量',
    ADD COLUMN received_qty DECIMAL(19, 4) DEFAULT 0 COMMENT '已发料数量',
    ADD COLUMN return_id BIGINT NULL COMMENT '退料单ID',
    ADD COLUMN actual_remain_qty DECIMAL(19, 4) NULL COMMENT '实际剩余数量',
    ADD COLUMN actual_consume_qty DECIMAL(19, 4) NULL COMMENT '实际消耗数量',
    ADD COLUMN expected_consume_qty DECIMAL(19, 4) NULL COMMENT '预期消耗数量',
    ADD COLUMN expected_remain_qty DECIMAL(19, 4) NULL COMMENT '预期剩余数量',
    ADD COLUMN return_time DATETIME NULL COMMENT '退料时间',
    ADD COLUMN return_by BIGINT NULL COMMENT '退料人ID',
    ADD COLUMN business_remark VARCHAR(500) NULL COMMENT '业务备注',
    ADD COLUMN factory_remark VARCHAR(500) NULL COMMENT '工厂备注';

-- 添加索引
CREATE INDEX idx_material_request_production_schedule ON material_request(production_schedule_id);
CREATE INDEX idx_material_request_factory ON material_request(factory_id);
CREATE INDEX idx_material_request_return ON material_request(return_id);

-- ==================== Step 2: MaterialRequestItem 表新增字段 ====================

ALTER TABLE material_request_item
    ADD COLUMN production_demand_qty DECIMAL(19, 4) DEFAULT 0 COMMENT '生产需求量',
    ADD COLUMN production_consumption DECIMAL(19, 4) NULL COMMENT '生产单耗',
    ADD COLUMN production_schedule_item_id BIGINT NULL COMMENT '排表明细ID';

-- 修复原有字段的列名（如果需要）
-- ALTER TABLE material_request_item CHANGE COLUMN production_consumption purchase_consumption DECIMAL(19, 4);

-- 添加索引
CREATE INDEX idx_material_request_item_schedule_item ON material_request_item(production_schedule_item_id);

-- ==================== Step 3: 迁移 ProductionMaterialRequest 数据到 MaterialRequest ====================

-- 为每个 ProductionMaterialRequest 创建对应的 MaterialRequest
-- 注意：这里假设 MaterialRequest 已存在（通过 bulk_order + bulk_material 关联）
-- 实际迁移需要根据业务逻辑调整

INSERT INTO material_request (
    created_at, updated_at, created_by, updated_by,
    material_id, supplier_id, bulk_order_id, bulk_bom_id, bulk_material_id,
    customer_id, style_id, status, category, is_purchased, is_customer_specified,
    demand_qty, purchase_qty, transfer_qty,
    production_schedule_id, factory_id, production_demand_qty, purchase_demand_qty, received_qty,
    return_id, actual_remain_qty, actual_consume_qty, expected_consume_qty, expected_remain_qty,
    return_time, return_by, business_remark, factory_remark
)
SELECT 
    pmr.created_at, pmr.updated_at, pmr.created_by, pmr.updated_by,
    pmr.material_id, pmr.supplier_id, pmr.bulk_order_id, pmr.bulk_bom_id, pmr.bulk_material_id,
    pmr.customer_id, pmr.style_id, 'EFFECTIVE', 'BULK', false, false,
    pmr.purchase_demand_qty, 0, 0,
    pmr.production_schedule_id, pmr.factory_id, pmr.production_demand_qty, pmr.purchase_demand_qty, pmr.received_qty,
    pmr.return_id, pmr.actual_remain_qty, pmr.actual_consume_qty, pmr.expected_consume_qty, pmr.expected_remain_qty,
    pmr.return_time, pmr.return_by, pmr.business_remark, pmr.factory_remark
FROM production_material_request pmr
WHERE NOT EXISTS (
    SELECT 1 FROM material_request mr 
    WHERE mr.bulk_order_id = pmr.bulk_order_id 
    AND mr.bulk_material_id = pmr.bulk_material_id
    AND mr.material_id = pmr.material_id
);

-- ==================== Step 4: 更新已存在的 MaterialRequest 的生产维度字段 ====================

UPDATE material_request mr
INNER JOIN production_material_request pmr ON mr.bulk_order_id = pmr.bulk_order_id 
    AND mr.bulk_material_id = pmr.bulk_material_id
    AND mr.material_id = pmr.material_id
SET 
    mr.production_schedule_id = pmr.production_schedule_id,
    mr.factory_id = pmr.factory_id,
    mr.production_demand_qty = pmr.production_demand_qty,
    mr.purchase_demand_qty = pmr.purchase_demand_qty,
    mr.received_qty = pmr.received_qty,
    mr.return_id = pmr.return_id,
    mr.actual_remain_qty = pmr.actual_remain_qty,
    mr.actual_consume_qty = pmr.actual_consume_qty,
    mr.expected_consume_qty = pmr.expected_consume_qty,
    mr.expected_remain_qty = pmr.expected_remain_qty,
    mr.return_time = pmr.return_time,
    mr.return_by = pmr.return_by,
    mr.business_remark = pmr.business_remark,
    mr.factory_remark = pmr.factory_remark;

-- ==================== Step 5: 迁移 ProductionMaterialRequestItem 数据到 MaterialRequestItem ====================

-- 更新已存在的 MaterialRequestItem 的生产维度字段
UPDATE material_request_item mri
INNER JOIN production_material_request_item pmri ON mri.bulk_order_item_id = pmri.bulk_order_item_id
INNER JOIN material_request mr ON mri.plan_id = mr.id
INNER JOIN production_material_request pmr ON pmri.request_id = pmr.id
    AND mr.bulk_order_id = pmr.bulk_order_id
    AND mr.bulk_material_id = pmr.bulk_material_id
SET 
    mri.production_demand_qty = pmri.demand_qty,
    mri.production_consumption = pmri.production_consumption,
    mri.production_schedule_item_id = pmri.production_schedule_item_id;

-- ==================== Step 6: 更新 MaterialBatch 的关联字段 ====================

-- 将 production_material_request_id 改为 material_request_id
ALTER TABLE material_batch
    ADD COLUMN material_request_id BIGINT NULL COMMENT '物料需求ID';

-- 迁移数据
UPDATE material_batch mb
INNER JOIN production_material_request pmr ON mb.production_material_request_id = pmr.id
INNER JOIN material_request mr ON mr.bulk_order_id = pmr.bulk_order_id
    AND mr.bulk_material_id = pmr.bulk_material_id
    AND mr.material_id = pmr.material_id
SET mb.material_request_id = mr.id
WHERE mb.production_material_request_id IS NOT NULL;

-- 删除旧字段
ALTER TABLE material_batch DROP COLUMN production_material_request_id;

-- ==================== Step 7: 更新 MaterialTransferSchedule 的关联字段 ====================

-- 检查是否需要更新（如果存在 request_id 字段）
-- ALTER TABLE material_transfer_schedule
--     ADD COLUMN request_id BIGINT NULL COMMENT '物料需求ID';

-- ==================== Step 8: 删除旧表 ====================

-- 注意：删除表前请确保数据已正确迁移
-- DROP TABLE IF EXISTS production_material_request_item;
-- DROP TABLE IF EXISTS production_material_request;

-- 建议先保留旧表，确认迁移成功后再删除
-- 可以重命名旧表作为备份
RENAME TABLE production_material_request_item TO production_material_request_item_backup;
RENAME TABLE production_material_request TO production_material_request_backup;
