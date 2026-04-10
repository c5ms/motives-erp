-- VasBomItem 新增状态和用料名称字段

-- 新增状态字段
ALTER TABLE vas_bom_item ADD COLUMN status VARCHAR(20) DEFAULT 'DRAFT';

-- 新增用料名称字段
ALTER TABLE vas_bom_item ADD COLUMN usage_name VARCHAR(100);

-- 更新现有数据：已采购的设为已确认
UPDATE vas_bom_item SET status = 'CONFIRMED' WHERE is_purchased = TRUE;

-- 添加注释
COMMENT ON COLUMN vas_bom_item.status IS '物料状态: DRAFT-待确认, CONFIRMED-已确认, CANCELED-已撤销';
COMMENT ON COLUMN vas_bom_item.usage_name IS '用料名称（如标签、衣架等）';