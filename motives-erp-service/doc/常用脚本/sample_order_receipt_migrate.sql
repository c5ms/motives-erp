-- 打样签收功能迁移：从 sample_order 抽取到 receive 子域 (MySQL)
-- 1. 创建签收主表
CREATE TABLE IF NOT EXISTS sample_order_receipt (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  version BIGINT DEFAULT 0,
  no VARCHAR(50) UNIQUE,
  sample_order_id BIGINT NOT NULL,
  receipt_date DATE,
  warehouse VARCHAR(100),
  remark VARCHAR(2000),
  status VARCHAR(20) DEFAULT 'DRAFT',
  sample_completed TINYINT(1) DEFAULT 0,
  total_quantity INT,
  create_at DATETIME,
  update_at DATETIME,
  INDEX idx_sample_order_id (sample_order_id)
);

-- 2. 创建签收明细表
CREATE TABLE IF NOT EXISTS sample_order_receipt_detail (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  version BIGINT DEFAULT 0,
  sample_order_receipt_id BIGINT NOT NULL,
  color VARCHAR(100),
  size VARCHAR(50),
  quantity INT,
  INDEX idx_receipt_id (sample_order_receipt_id)
);

-- 3. 若有旧数据需迁移，可参考以下逻辑（需根据实际单号规则调整）：
-- 为 sample_order_receipt_item 中有数据的订单创建对应 sample_order_receipt 及 sample_order_receipt_detail
-- 迁移完成后可删除 sample_order 的 warehouse/receipt_date/receipt_remark 列及 sample_order_receipt_item 表
