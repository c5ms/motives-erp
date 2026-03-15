-- 盘点单明细：增加 stock_id（库存 v2），完成时只处理非空
ALTER TABLE inventory_collate_order_item ADD COLUMN stock_id BIGINT NULL;

-- 生产核料单明细：增加 stock_id
ALTER TABLE production_material_return_item ADD COLUMN stock_id BIGINT NULL;
