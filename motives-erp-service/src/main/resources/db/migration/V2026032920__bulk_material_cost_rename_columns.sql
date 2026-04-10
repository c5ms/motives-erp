-- 重命名 bulk_material_cost 表字段
ALTER TABLE bulk_material_cost CHANGE COLUMN out_qty consume_qty DECIMAL(18,4);
ALTER TABLE bulk_material_cost CHANGE COLUMN unit_price invoice_unit_price DECIMAL(18,4);
ALTER TABLE bulk_material_cost CHANGE COLUMN out_amount consume_amount DECIMAL(18,4);

-- 添加新增字段
ALTER TABLE bulk_material_cost ADD COLUMN receipt_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN settlement_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN production_schedule_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN supplier_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN factory_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN customer_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN style_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN bulk_order_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN contract_id BIGINT;
ALTER TABLE bulk_material_cost ADD COLUMN currency VARCHAR(20);
ALTER TABLE bulk_material_cost ADD COLUMN ship_date DATE;