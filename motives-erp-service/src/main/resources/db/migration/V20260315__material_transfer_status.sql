-- 物料调拨计划状态（由调拨单控制）
ALTER TABLE material_transfer ADD COLUMN transfer_status VARCHAR(30) NULL DEFAULT 'ORDER_PENDING';
