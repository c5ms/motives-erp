-- 迁移脚本：创建出货利润账表 shipment_profit_ledger
-- 业务含义：记录出货产生的利润收益（沉淀账目），支持 EXPORT/SALES/MARGIN 三种利润类型

CREATE TABLE shipment_profit_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    shipment_id BIGINT NOT NULL COMMENT '出货单ID',
    
    -- 归属主体（多外键+type标记）
    owner_company_id BIGINT NULL COMMENT '获益方-公司ID',
    owner_factory_id BIGINT NULL COMMENT '获益方-加工厂ID',
    owner_type VARCHAR(20) NULL COMMENT '获益方类型标记（COMPANY/FACTORY），MARGIN时为空',
    owner_name VARCHAR(100) NULL COMMENT '获益方名称',
    
    -- 交易对手（多外键+type标记）
    counterparty_company_id BIGINT NULL COMMENT '交易方-公司ID',
    counterparty_customer_id BIGINT NULL COMMENT '交易方-客户ID',
    counterparty_supplier_id BIGINT NULL COMMENT '交易方-供应商ID',
    counterparty_factory_id BIGINT NULL COMMENT '交易方-加工厂ID',
    counterparty_type VARCHAR(20) NULL COMMENT '交易方类型标记（COMPANY/CUSTOMER/SUPPLIER/FACTORY），MARGIN时为空',
    counterparty_name VARCHAR(100) NULL COMMENT '交易方名称',
    
    -- 业务分类
    profit_type VARCHAR(20) NOT NULL COMMENT '利润类型（EXPORT/SALES/MARGIN）',
    good_type VARCHAR(20) NOT NULL COMMENT '商品类型（BULK/MATERIAL）',
    
    -- 金额数据
    income_usd DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '收入（美元）',
    cost_usd DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '成本（美元）',
    profit_usd DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '毛利（美元）',
    profit_rate DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '毛利率（%）',
    
    -- 日期数量
    profit_date DATE NOT NULL COMMENT '利润确认日',
    quantity INT NOT NULL DEFAULT 0 COMMENT '关联数量',
    
    -- 创建时间
    create_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 外键约束
    CONSTRAINT fk_profit_shipment FOREIGN KEY (shipment_id) REFERENCES bulk_shipment(id),
    CONSTRAINT fk_profit_owner_company FOREIGN KEY (owner_company_id) REFERENCES company(id),
    CONSTRAINT fk_profit_owner_factory FOREIGN KEY (owner_factory_id) REFERENCES factory(id),
    CONSTRAINT fk_profit_counterparty_company FOREIGN KEY (counterparty_company_id) REFERENCES company(id),
    CONSTRAINT fk_profit_counterparty_customer FOREIGN KEY (counterparty_customer_id) REFERENCES customer(id),
    CONSTRAINT fk_profit_counterparty_supplier FOREIGN KEY (counterparty_supplier_id) REFERENCES supplier(id),
    CONSTRAINT fk_profit_counterparty_factory FOREIGN KEY (counterparty_factory_id) REFERENCES factory(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出货利润账';

-- 索引
CREATE INDEX idx_profit_shipment ON shipment_profit_ledger(shipment_id);
CREATE INDEX idx_profit_owner_company ON shipment_profit_ledger(owner_company_id);
CREATE INDEX idx_profit_owner_type ON shipment_profit_ledger(owner_type);
CREATE INDEX idx_profit_profit_type ON shipment_profit_ledger(profit_type);
CREATE INDEX idx_profit_profit_date ON shipment_profit_ledger(profit_date);