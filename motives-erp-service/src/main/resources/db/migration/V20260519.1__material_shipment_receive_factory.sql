-- 为 material_shipment 表添加收料工厂字段
-- 规则：物料出运时记录当时的收料工厂快照，保持历史数据不变

ALTER TABLE material_shipment ADD COLUMN receive_factory_id BIGINT;

-- 从 material_batch 继承收料工厂数据
UPDATE material_shipment ms
SET receive_factory_id = (
    SELECT mb.receive_factory_id
    FROM material_batch mb
    WHERE mb.id = ms.material_batch_id
)
WHERE ms.material_batch_id IS NOT NULL;

-- 添加外键约束（可选，根据实际需求）
-- ALTER TABLE material_shipment ADD CONSTRAINT fk_material_shipment_receive_factory
--     FOREIGN KEY (receive_factory_id) REFERENCES factory(id);