-- 删除 material_batch 表的 dispatch_qty 字段，与 expectedQty 重复
ALTER TABLE material_batch DROP COLUMN dispatch_qty;