-- 迁移脚本：扩展出货成本账表 bulk_shipment_company_cost
-- 业务含义：记录出货产生的成本支出（沉淀账目），新增归属主体扩展、交易对手、日期数量字段

-- 归属主体扩展（统一命名：owner_*）
ALTER TABLE bulk_shipment_company_cost ADD COLUMN owner_company_id BIGINT NULL COMMENT '承担方-公司ID';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN owner_factory_id BIGINT NULL COMMENT '承担方-加工厂ID';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN owner_type VARCHAR(20) NOT NULL DEFAULT 'COMPANY' COMMENT '承担方类型标记（COMPANY/FACTORY）';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN owner_name VARCHAR(100) NULL COMMENT '承担方名称';

-- 交易对手新增
ALTER TABLE bulk_shipment_company_cost ADD COLUMN counterparty_company_id BIGINT NULL COMMENT '收款方-公司ID';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN counterparty_customer_id BIGINT NULL COMMENT '收款方-客户ID';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN counterparty_supplier_id BIGINT NULL COMMENT '收款方-供应商ID';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN counterparty_factory_id BIGINT NULL COMMENT '收款方-加工厂ID';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN counterparty_type VARCHAR(20) NULL COMMENT '收款方类型标记（COMPANY/CUSTOMER/SUPPLIER/FACTORY）';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN counterparty_name VARCHAR(100) NULL COMMENT '交易对手名称';

-- 日期数量新增
ALTER TABLE bulk_shipment_company_cost ADD COLUMN cost_date DATE NULL COMMENT '成本发生日（出口报关日）';
ALTER TABLE bulk_shipment_company_cost ADD COLUMN quantity INT NULL DEFAULT 0 COMMENT '关联数量（出货数量）';

-- 数据迁移：现有数据从 company_id/company_name 迁移到 owner_company_id/owner_name
UPDATE bulk_shipment_company_cost SET owner_company_id = company_id WHERE company_id IS NOT NULL;
UPDATE bulk_shipment_company_cost SET owner_name = company_name WHERE company_name IS NOT NULL;
UPDATE bulk_shipment_company_cost SET owner_type = 'COMPANY' WHERE owner_type IS NULL OR owner_type = '';

-- 外键约束
ALTER TABLE bulk_shipment_company_cost ADD CONSTRAINT fk_cost_owner_company FOREIGN KEY (owner_company_id) REFERENCES company(id);
ALTER TABLE bulk_shipment_company_cost ADD CONSTRAINT fk_cost_owner_factory FOREIGN KEY (owner_factory_id) REFERENCES factory(id);
ALTER TABLE bulk_shipment_company_cost ADD CONSTRAINT fk_cost_counterparty_company FOREIGN KEY (counterparty_company_id) REFERENCES company(id);
ALTER TABLE bulk_shipment_company_cost ADD CONSTRAINT fk_cost_counterparty_customer FOREIGN KEY (counterparty_customer_id) REFERENCES customer(id);
ALTER TABLE bulk_shipment_company_cost ADD CONSTRAINT fk_cost_counterparty_supplier FOREIGN KEY (counterparty_supplier_id) REFERENCES supplier(id);
ALTER TABLE bulk_shipment_company_cost ADD CONSTRAINT fk_cost_counterparty_factory FOREIGN KEY (counterparty_factory_id) REFERENCES factory(id);

-- 索引
CREATE INDEX idx_cost_owner_type ON bulk_shipment_company_cost(owner_type);
CREATE INDEX idx_cost_counterparty_type ON bulk_shipment_company_cost(counterparty_type);
CREATE INDEX idx_cost_cost_date ON bulk_shipment_company_cost(cost_date);
CREATE INDEX idx_cost_owner_company ON bulk_shipment_company_cost(owner_company_id);