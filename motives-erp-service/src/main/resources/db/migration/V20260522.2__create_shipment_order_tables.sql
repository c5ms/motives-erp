-- 创建出货单表
CREATE TABLE shipment_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    create_by BIGINT NOT NULL,
    create_at DATETIME NOT NULL,
    update_by BIGINT,
    update_at DATETIME,
    no VARCHAR(50) UNIQUE,
    loading_no VARCHAR(100),
    customer_id BIGINT,
    receive_factory_id BIGINT,
    good_type VARCHAR(20),
    invoice_no VARCHAR(100),
    delivery_date DATE,
    port_of_loading VARCHAR(100),
    port_of_destination VARCHAR(100),
    shipper VARCHAR(100),
    consignee VARCHAR(100),
    consignee_address VARCHAR(200),
    notifier VARCHAR(100),
    loading_contact VARCHAR(100),
    transport_type VARCHAR(50),
    container_type VARCHAR(50),
    container_quantity INT,
    packing_description VARCHAR(500),
    status VARCHAR(20),
    remark VARCHAR(1000),
    CONSTRAINT fk_shipment_order_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
    CONSTRAINT fk_shipment_order_receive_factory FOREIGN KEY (receive_factory_id) REFERENCES factory(id)
);

-- 创建出货单商品明细表
CREATE TABLE shipment_order_good (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    create_by BIGINT NOT NULL,
    create_at DATETIME NOT NULL,
    update_by BIGINT,
    update_at DATETIME,
    shipment_order_id BIGINT NOT NULL,
    good_type VARCHAR(20),
    packing_unit VARCHAR(50),
    estimated_qty INT,
    estimated_weight DECIMAL(18, 8),
    estimated_volume DECIMAL(18, 8),
    actual_qty INT,
    actual_weight DECIMAL(18, 8),
    actual_volume DECIMAL(18, 8),
    is_loaded TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_shipment_order_good_shipment_order FOREIGN KEY (shipment_order_id) REFERENCES shipment_order(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_shipment_order_no ON shipment_order(no);
CREATE INDEX idx_shipment_order_customer_id ON shipment_order(customer_id);
CREATE INDEX idx_shipment_order_status ON shipment_order(status);
CREATE INDEX idx_shipment_order_delivery_date ON shipment_order(delivery_date);
CREATE INDEX idx_shipment_order_good_shipment_order_id ON shipment_order_good(shipment_order_id);
