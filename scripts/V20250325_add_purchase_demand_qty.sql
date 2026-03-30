-- 生产物料需求明细表新增字段
ALTER TABLE production_material_request_item 
ADD COLUMN purchase_demand_qty DECIMAL(18,4) DEFAULT 0 COMMENT '采购需求数量',
ADD COLUMN purchase_consumption DECIMAL(18,4) DEFAULT NULL COMMENT '采购单耗';

-- 生产物料需求主表新增字段
ALTER TABLE production_material_request 
ADD COLUMN purchase_demand_qty DECIMAL(18,4) DEFAULT 0 COMMENT '采购需求数量';

-- 初始化历史数据
UPDATE production_material_request_item i
JOIN production_material_request r ON i.request_id = r.id
JOIN bulk_bom_material bm ON r.bulk_material_id = bm.id
SET i.purchase_consumption = bm.purchase_consumption,
    i.purchase_demand_qty = ROUND(i.demand_qty / NULLIF(bm.production_consumption, 0) * COALESCE(bm.purchase_consumption, 0), 4)
WHERE bm.production_consumption > 0 AND bm.production_consumption IS NOT NULL;

-- 汇总到主表
UPDATE production_material_request r
SET purchase_demand_qty = (
    SELECT COALESCE(SUM(purchase_demand_qty), 0) 
    FROM production_material_request_item 
    WHERE request_id = r.id
);