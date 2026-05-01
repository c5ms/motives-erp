-- ShipmentCostLedger 字段赋值改造 - 货代实体关联
-- 改造目标：BulkShipmentCostDetail 和 BulkMaterialCostFreight 增加 Forwarder 实体关联

-- ========== BulkShipmentCostDetail 增加 forwarder_id ==========
ALTER TABLE bulk_shipment_cost_detail 
ADD COLUMN forwarder_id BIGINT NULL,
ADD CONSTRAINT fk_bulk_shipment_cost_detail_forwarder 
FOREIGN KEY (forwarder_id) REFERENCES sys_forwarder(id);

-- ========== BulkMaterialCostFreight 增加 forwarder_id ==========
ALTER TABLE bulk_material_cost_freight 
ADD COLUMN forwarder_id BIGINT NULL,
ADD CONSTRAINT fk_bulk_material_cost_freight_forwarder 
FOREIGN KEY (forwarder_id) REFERENCES sys_forwarder(id);

-- ========== 验证字段新增结果 ==========
-- 查询验证：bulk_shipment_cost_detail 中 forwarder_id 字段是否存在
-- SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'bulk_shipment_cost_detail' AND column_name = 'forwarder_id';

-- 查询验证：bulk_material_cost_freight 中 forwarder_id 字段是否存在
-- SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'bulk_material_cost_freight' AND column_name = 'forwarder_id';