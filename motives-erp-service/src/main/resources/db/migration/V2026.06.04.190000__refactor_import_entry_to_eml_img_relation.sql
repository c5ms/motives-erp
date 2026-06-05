-- 修改进口申报条目表：将 emlImgNo 改为多对一关联到 SasNptsEmlImg
-- 业务背景：通过关联直接获取商品信息，简化查询逻辑

-- 删除旧唯一索引
ALTER TABLE import_entry DROP INDEX uk_import_order_eml_item;

-- 删除旧字段
ALTER TABLE import_entry DROP COLUMN eml_head_id;
ALTER TABLE import_entry DROP COLUMN eml_img_no;

-- 添加新字段：eml_img_id 关联到 sas_npts_eml_img
ALTER TABLE import_entry ADD COLUMN eml_img_id BIGINT NOT NULL COMMENT '电子手册料件ID';

-- 添加外键约束
ALTER TABLE import_entry 
    ADD CONSTRAINT fk_import_entry_eml_img 
    FOREIGN KEY (eml_img_id) REFERENCES sas_npts_eml_img(id);

-- 创建新唯一索引：同一进口单下，相同料件只能有一条申报条目
CREATE UNIQUE INDEX uk_import_order_eml_img ON import_entry(import_order_id, eml_img_id);

-- 创建外键索引（优化查询性能）
CREATE INDEX idx_import_entry_eml_img ON import_entry(eml_img_id);