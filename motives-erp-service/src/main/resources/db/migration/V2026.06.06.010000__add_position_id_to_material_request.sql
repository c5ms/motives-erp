-- MaterialRequest 添加采购岗位字段
-- 业务背景：固化物料需求创建时的采购岗位，用于数据权限过滤，不再通过 BulkMaterial 间接获取

-- 添加字段
ALTER TABLE material_request ADD COLUMN position_id BIGINT COMMENT '采购岗位ID';

-- 添加外键约束
ALTER TABLE material_request
    ADD CONSTRAINT fk_material_request_position
    FOREIGN KEY (position_id) REFERENCES purchase_position(id);

-- 创建索引
CREATE INDEX idx_material_request_position_id ON material_request(position_id);

-- 历史数据填充：从 BulkMaterial 当前岗位复制
UPDATE material_request mr
SET position_id = (
    SELECT bm.position_id
    FROM bulk_bom_material bm
    WHERE bm.id = mr.bulk_material_id
      AND bm.position_id IS NOT NULL
)
WHERE mr.bulk_material_id IS NOT NULL;
