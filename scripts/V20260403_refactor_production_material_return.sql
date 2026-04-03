-- 核料单重构：production_material_request 新增核料字段
ALTER TABLE production_material_request
  ADD COLUMN return_id bigint NULL,
  ADD COLUMN actual_remain_qty decimal(18, 8) NULL,
  ADD COLUMN actual_consume_qty decimal(18, 8) NULL,
  ADD COLUMN return_time datetime(6) NULL,
  ADD COLUMN return_by bigint NULL,
  ADD COLUMN business_remark varchar(500) NULL,
  ADD COLUMN factory_remark varchar(500) NULL,
  ADD COLUMN expected_consume_qty decimal(18, 8) NULL,
  ADD COLUMN expected_remain_qty decimal(18, 8) NULL;

-- 添加索引和外键
CREATE INDEX idx_request_return ON production_material_request (return_id);

ALTER TABLE production_material_request
  ADD CONSTRAINT FK_request_return 
  FOREIGN KEY (return_id) 
  REFERENCES production_material_return (id);

-- 删除 production_material_return_item 表
DROP TABLE IF EXISTS production_material_return_item;