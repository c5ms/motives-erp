-- 重命名表 material_purchase_shipment -> material_shipment
ALTER TABLE IF EXISTS material_purchase_shipment RENAME TO material_shipment;

-- 重命名字段 material_purchase_shipment_id -> material_shipment_id
ALTER TABLE material_purchase_receipt_item 
  CHANGE COLUMN material_purchase_shipment_id material_shipment_id BIGINT;

ALTER TABLE delivery_booking_fee_allocation 
  CHANGE COLUMN material_purchase_shipment_id material_shipment_id BIGINT;

ALTER TABLE bulk_material_cost_freight 
  CHANGE COLUMN material_purchase_shipment_id material_shipment_id BIGINT;