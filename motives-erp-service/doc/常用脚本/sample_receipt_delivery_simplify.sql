-- 样衣接收和交付简化：移除表体，改为直接录入数量；库存样衣去掉 color/size
-- 执行顺序重要：先迁移 inventory_log 关联，再删除明细表

-- 1. inventory_log: 添加新字段并迁移数据（在删除明细表前执行）
ALTER TABLE inventory_log ADD COLUMN sample_order_receipt_id BIGINT NULL;
ALTER TABLE inventory_log ADD COLUMN sample_order_delivery_id BIGINT NULL;
UPDATE inventory_log il SET sample_order_receipt_id = (
  SELECT sord.sample_order_receipt_id FROM sample_order_receipt_detail sord WHERE sord.id = il.sample_order_receipt_item_id
) WHERE il.sample_order_receipt_item_id IS NOT NULL;
UPDATE inventory_log il SET sample_order_delivery_id = (
  SELECT sod.sample_order_delivery_id FROM sample_order_delivery_item sod WHERE sod.id = il.sample_order_delivery_item_id
) WHERE il.sample_order_delivery_item_id IS NOT NULL;
ALTER TABLE inventory_log DROP COLUMN sample_order_receipt_item_id;
ALTER TABLE inventory_log DROP COLUMN sample_order_delivery_item_id;

-- 2. sample_order_receipt: total_quantity -> quantity，删除明细表
ALTER TABLE sample_order_receipt ADD COLUMN quantity INT NULL;
UPDATE sample_order_receipt SET quantity = total_quantity WHERE total_quantity IS NOT NULL;
ALTER TABLE sample_order_receipt DROP COLUMN total_quantity;
DROP TABLE IF EXISTS sample_order_receipt_detail;

-- 3. sample_order_delivery: total_quantity -> quantity，删除明细表
ALTER TABLE sample_order_delivery ADD COLUMN quantity INT NULL;
UPDATE sample_order_delivery SET quantity = total_quantity WHERE total_quantity IS NOT NULL;
ALTER TABLE sample_order_delivery DROP COLUMN total_quantity;
DROP TABLE IF EXISTS sample_order_delivery_item;

-- 4. sample_usage: total_quantity -> quantity，删除明细表
ALTER TABLE sample_usage ADD COLUMN quantity INT NULL;
UPDATE sample_usage SET quantity = total_quantity WHERE total_quantity IS NOT NULL;
ALTER TABLE sample_usage DROP COLUMN total_quantity;
DROP TABLE IF EXISTS sample_usage_item;
