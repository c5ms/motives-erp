-- 库存v2调拨单表
CREATE TABLE IF NOT EXISTS stock_transfer_order (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    create_at DATETIME(6),
    update_at DATETIME(6),
    no VARCHAR(50) NOT NULL UNIQUE,
    style_id BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    remark VARCHAR(500),
    CONSTRAINT fk_stock_transfer_order_style FOREIGN KEY (style_id) REFERENCES sys_style(id)
);

-- 物料调拨计划关联库存v2调拨单
ALTER TABLE material_transfer ADD COLUMN stock_transfer_order_id BIGINT NULL;
ALTER TABLE material_transfer ADD CONSTRAINT fk_material_transfer_stock_order
    FOREIGN KEY (stock_transfer_order_id) REFERENCES stock_transfer_order(id);
