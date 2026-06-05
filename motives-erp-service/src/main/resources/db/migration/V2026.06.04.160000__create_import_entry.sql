-- 创建进口申报条目表
-- 业务背景：汇总相同手册+项号的保税物料，用于海关申报

CREATE TABLE import_entry (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    version BIGINT NOT NULL COMMENT '版本号',
    import_order_id BIGINT NOT NULL COMMENT '所属进口单ID',
    eml_head_id BIGINT NOT NULL COMMENT '电子手册ID',
    eml_img_no INT NOT NULL COMMENT '手册项号',
    bonded_qty DECIMAL(20,4) NOT NULL COMMENT '汇总保税数量',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by VARCHAR(100) COMMENT '创建人',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by VARCHAR(100) COMMENT '更新人'
) COMMENT '进口申报条目';

-- 创建唯一索引：同一进口单下，相同手册+项号只能有一条申报条目
CREATE UNIQUE INDEX uk_import_order_eml_item ON import_entry(import_order_id, eml_head_id, eml_img_no);

-- 创建外键索引（优化查询性能）
CREATE INDEX idx_import_entry_import_order ON import_entry(import_order_id);
CREATE INDEX idx_import_entry_eml_head ON import_entry(eml_head_id);