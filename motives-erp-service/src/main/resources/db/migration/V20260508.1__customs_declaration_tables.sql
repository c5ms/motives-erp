-- 报关受理表
CREATE TABLE customs_declaration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    no VARCHAR(50) UNIQUE,
    good_type VARCHAR(20),
    trade_mode VARCHAR(30),
    customer_id BIGINT,
    buyer_id BIGINT,
    seller_id BIGINT,
    currency VARCHAR(20),
    port_of_loading VARCHAR(100),
    port_of_destination VARCHAR(100),
    remark VARCHAR(1000),
    invoice_nos JSON,
    status VARCHAR(50),
    total_gross_weight DECIMAL(18,8),
    total_net_weight DECIMAL(18,8),
    total_boxes INT,
    total_volume DECIMAL(18,8),
    total_value DECIMAL(18,8),
    total_container_quantity INT,
    create_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

-- 报关受理文件表
CREATE TABLE customs_declaration_file (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customs_declaration_id BIGINT NOT NULL,
    invoice_no VARCHAR(100),
    good_type VARCHAR(20),
    group_invoice_no VARCHAR(100),
    group_split_label VARCHAR(100),
    group_eml_head_id BIGINT,
    cus_declare_head_id BIGINT,
    remark VARCHAR(1000),
    create_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

-- DeliveryRequest 新增字段
ALTER TABLE delivery_request
ADD COLUMN delivery_status VARCHAR(20) DEFAULT 'PENDING',
ADD COLUMN customs_status VARCHAR(20) DEFAULT 'PENDING',
ADD COLUMN customs_declaration_id BIGINT;

-- BulkShipment 新增字段
ALTER TABLE bulk_shipment
ADD COLUMN customs_declaration_id BIGINT;

-- MaterialShipment 新增字段
ALTER TABLE material_shipment
ADD COLUMN customs_declaration_id BIGINT;

-- CusDeclareHead 新增字段
ALTER TABLE cus_declare_head
ADD COLUMN customs_declaration_id BIGINT;

-- 索引创建
CREATE INDEX idx_customs_declaration_customer ON customs_declaration(customer_id);
CREATE INDEX idx_customs_declaration_status ON customs_declaration(status);
CREATE INDEX idx_customs_declaration_ports ON customs_declaration(port_of_loading, port_of_destination);

CREATE INDEX idx_delivery_request_delivery_status ON delivery_request(delivery_status);
CREATE INDEX idx_delivery_request_customs_status ON delivery_request(customs_status);
CREATE INDEX idx_delivery_request_customs_declaration ON delivery_request(customs_declaration_id);

CREATE INDEX idx_bulk_shipment_customs_declaration ON bulk_shipment(customs_declaration_id);
CREATE INDEX idx_material_shipment_customs_declaration ON material_shipment(customs_declaration_id);
CREATE INDEX idx_cus_declare_head_customs_declaration ON cus_declare_head(customs_declaration_id);

-- 外键约束（可选，根据实际需求添加）
-- ALTER TABLE customs_declaration_file
-- ADD CONSTRAINT fk_customs_declaration_file_customs_declaration
-- FOREIGN KEY (customs_declaration_id) REFERENCES customs_declaration(id);

-- ALTER TABLE delivery_request
-- ADD CONSTRAINT fk_delivery_request_customs_declaration
-- FOREIGN KEY (customs_declaration_id) REFERENCES customs_declaration(id);
