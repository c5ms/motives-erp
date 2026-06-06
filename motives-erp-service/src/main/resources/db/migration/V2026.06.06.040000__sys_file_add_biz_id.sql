-- SysFile 新增业务单据ID字段
-- 业务背景：支持文件按业务单据关联，category 作为业务单据类型，bizId 作为业务单据ID

-- 新增 biz_id 字段
ALTER TABLE sys_file ADD COLUMN biz_id BIGINT COMMENT '业务单据ID';

-- 创建索引（category + bizId 组合查询）
CREATE INDEX idx_sys_file_category_biz_id ON sys_file(category, biz_id);

-- 注释：category 字段语义调整，从"业务分类标签"变为"业务单据类型"（如 PurchaseOrder、MaterialReceipt）