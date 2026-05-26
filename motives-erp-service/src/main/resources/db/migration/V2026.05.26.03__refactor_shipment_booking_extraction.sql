-- =====================================================
-- 数据库迁移脚本：出运订舱分离重构
-- 生成时间：2026-05-26
-- 说明：创建 shipment_booking 表，迁移物流字段和费用关联
-- =====================================================

-- 注意：执行前请备份数据库！

-- =====================================================
-- 第一步：创建 shipment_booking 表
-- =====================================================

CREATE TABLE IF NOT EXISTS shipment_booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by BIGINT NULL COMMENT '创建人ID',
    updated_by BIGINT NULL COMMENT '更新人ID',
    
    no VARCHAR(50) UNIQUE COMMENT '订舱单号',
    customer_id BIGINT NULL COMMENT '客户ID',
    good_type VARCHAR(20) DEFAULT 'BULK' COMMENT '货物类型',
    product_name VARCHAR(200) NULL COMMENT '产品名称',
    product_name_en VARCHAR(200) NULL COMMENT '产品名称英文',
    invoice_nos JSON NULL COMMENT '发票号列表',
    
    port_of_loading VARCHAR(100) NULL COMMENT '起运港',
    port_of_destination VARCHAR(100) NULL COMMENT '目的港',
    consignee VARCHAR(100) NULL COMMENT '收货人',
    consignee_en VARCHAR(100) NULL COMMENT '收货人英文',
    consignee_address VARCHAR(200) NULL COMMENT '收货人地址',
    notifier VARCHAR(100) NULL COMMENT '通知人',
    loading_contact VARCHAR(100) NULL COMMENT '装运联系人',
    
    warehouse_date DATE NULL COMMENT '计划入仓日期',
    delivery_date DATE NULL COMMENT '计划交货日期',
    container_type VARCHAR(50) NULL COMMENT '柜型',
    container_quantity INT NULL COMMENT '柜量',
    transport_type VARCHAR(50) NULL COMMENT '运输方式',
    
    total_estimated_qty INT NULL COMMENT '预估总数量',
    total_estimated_weight DECIMAL(19, 4) NULL COMMENT '预估总重量',
    total_estimated_volume DECIMAL(19, 4) NULL COMMENT '预估总体积',
    total_actual_qty INT NULL COMMENT '实际总数量',
    total_actual_weight DECIMAL(19, 4) NULL COMMENT '实际总重量',
    total_actual_volume DECIMAL(19, 4) NULL COMMENT '实际总体积',
    
    packing_date DATE NULL COMMENT '实际装箱日期',
    fee_allocation_method VARCHAR(30) DEFAULT 'VOLUME' COMMENT '费用分摊方式',
    remark VARCHAR(1000) NULL COMMENT '备注',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出运订舱单';

-- 创建索引
CREATE INDEX idx_shipment_booking_customer ON shipment_booking(customer_id);
CREATE INDEX idx_shipment_booking_status ON shipment_booking(status);
CREATE INDEX idx_shipment_booking_no ON shipment_booking(no);

-- =====================================================
-- 第二步：shipment_order 表新增 booking_id 字段
-- =====================================================

ALTER TABLE shipment_order 
    ADD COLUMN IF NOT EXISTS booking_id BIGINT NULL COMMENT '关联订舱单ID';

CREATE INDEX IF NOT EXISTS idx_shipment_order_booking ON shipment_order(booking_id);

-- =====================================================
-- 第三步：shipment_fee 表新增 booking_id 字段
-- =====================================================

ALTER TABLE shipment_fee 
    ADD COLUMN IF NOT EXISTS booking_id BIGINT NULL COMMENT '关联订舱单ID';

CREATE INDEX IF NOT EXISTS idx_shipment_fee_booking ON shipment_fee(booking_id);

-- =====================================================
-- 第四步：logistics_fee_allocation 表新增 booking_id 字段
-- =====================================================

ALTER TABLE logistics_fee_allocation 
    ADD COLUMN IF NOT EXISTS booking_id BIGINT NULL COMMENT '关联订舱单ID';

CREATE INDEX IF NOT EXISTS idx_logistics_fee_allocation_booking ON logistics_fee_allocation(booking_id);

-- =====================================================
-- 第五步：数据迁移 - 为历史 ShipmentOrder 创建 ShipmentBooking
-- =====================================================

-- 规则：为每个已有物流数据的 ShipmentOrder 创建对应的 ShipmentBooking
-- 条件：shipment_order 有物流字段数据（如 port_of_loading 等）或有费用

INSERT INTO shipment_booking (
    created_at, updated_at, created_by, updated_by,
    no, customer_id, good_type, product_name, product_name_en, invoice_nos,
    port_of_loading, port_of_destination, consignee, consignee_en, consignee_address,
    notifier, loading_contact, warehouse_date, delivery_date,
    container_type, container_quantity, transport_type,
    total_estimated_qty, total_estimated_weight, total_estimated_volume,
    total_actual_qty, total_actual_weight, total_actual_volume,
    packing_date, fee_allocation_method, remark, status
)
SELECT 
    so.created_at, so.updated_at, so.created_by, so.updated_by,
    CONCAT('BK-', so.no) AS no,
    so.customer_id,
    so.good_type,
    NULL AS product_name,
    NULL AS product_name_en,
    JSON_ARRAY(so.invoice_no) AS invoice_nos,
    so.port_of_loading,
    so.port_of_destination,
    so.consignee,
    so.consignee_en,
    so.consignee_address,
    so.notifier,
    so.loading_contact,
    so.warehouse_date,
    so.delivery_date,
    so.container_type,
    so.container_quantity,
    so.transport_type,
    so.total_estimated_qty,
    so.total_estimated_weight,
    so.total_estimated_volume,
    so.total_actual_qty,
    so.total_actual_weight,
    so.total_actual_volume,
    so.packing_date,
    so.fee_allocation_method,
    so.remark,
    CASE 
        WHEN so.shipment_progress = 'BOOKED' THEN 'BOOKED'
        WHEN so.shipment_progress = 'BOOKING' THEN 'BOOKING'
        WHEN so.shipment_progress = 'SUBMITTED' THEN 'SUBMITTED'
        ELSE 'DRAFT'
    END AS status
FROM shipment_order so
WHERE so.port_of_loading IS NOT NULL 
   OR so.port_of_destination IS NOT NULL
   OR so.container_type IS NOT NULL
   OR EXISTS (SELECT 1 FROM shipment_fee sf WHERE sf.shipment_order_id = so.id);

-- =====================================================
-- 第六步：数据迁移 - 更新 shipment_order 的 booking_id
-- =====================================================

UPDATE shipment_order so
INNER JOIN shipment_booking sb ON sb.no = CONCAT('BK-', so.no)
SET so.booking_id = sb.id
WHERE so.port_of_loading IS NOT NULL 
   OR so.port_of_destination IS NOT NULL
   OR so.container_type IS NOT NULL
   OR EXISTS (SELECT 1 FROM shipment_fee sf WHERE sf.shipment_order_id = so.id);

-- =====================================================
-- 第七步：数据迁移 - 更新 shipment_fee 的 booking_id
-- =====================================================

UPDATE shipment_fee sf
INNER JOIN shipment_order so ON sf.shipment_order_id = so.id
INNER JOIN shipment_booking sb ON sb.id = so.booking_id
SET sf.booking_id = sb.id
WHERE sf.shipment_order_id IS NOT NULL AND so.booking_id IS NOT NULL;

-- =====================================================
-- 第八步：数据迁移 - 更新 logistics_fee_allocation 的 booking_id
-- =====================================================

UPDATE logistics_fee_allocation lfa
INNER JOIN shipment_order so ON lfa.shipment_order_id = so.id
INNER JOIN shipment_booking sb ON sb.id = so.booking_id
SET lfa.booking_id = sb.id
WHERE lfa.shipment_order_id IS NOT NULL AND so.booking_id IS NOT NULL;

-- =====================================================
-- 第九步：删除 shipment_order 的物流字段（可选，建议保留过渡期）
-- =====================================================

-- 注意：以下字段删除操作建议在确认迁移成功后手动执行
-- 当前脚本保留这些字段以便过渡期使用

-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS port_of_loading;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS port_of_destination;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS consignee;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS consignee_en;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS consignee_address;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS notifier;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS loading_contact;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS warehouse_date;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS delivery_date;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS container_type;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS container_quantity;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS transport_type;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS total_estimated_qty;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS total_estimated_weight;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS total_estimated_volume;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS total_actual_qty;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS total_actual_weight;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS total_actual_volume;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS packing_date;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS fee_allocation_method;
-- ALTER TABLE shipment_order DROP COLUMN IF EXISTS shipment_progress;

-- =====================================================
-- 验证脚本
-- =====================================================

-- 验证 shipment_booking 表是否存在
SELECT TABLE_NAME FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shipment_booking';

-- 验证 shipment_order 的 booking_id 字段是否存在
SELECT COLUMN_NAME FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME = 'shipment_order' AND COLUMN_NAME = 'booking_id';

-- 验证 shipment_fee 的 booking_id 字段是否存在
SELECT COLUMN_NAME FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME = 'shipment_fee' AND COLUMN_NAME = 'booking_id';

-- 验证 logistics_fee_allocation 的 booking_id 字段是否存在
SELECT COLUMN_NAME FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME = 'logistics_fee_allocation' AND COLUMN_NAME = 'booking_id';

-- 验证数据迁移结果
SELECT 
    COUNT(*) AS total_booking_created,
    SUM(CASE WHEN so.booking_id IS NOT NULL THEN 1 ELSE 0 END) AS orders_with_booking,
    SUM(CASE WHEN sf.booking_id IS NOT NULL THEN 1 ELSE 0 END) AS fees_with_booking
FROM shipment_booking sb
LEFT JOIN shipment_order so ON so.booking_id = sb.id
LEFT JOIN shipment_fee sf ON sf.booking_id = sb.id;

-- =====================================================
-- 回滚脚本（如需回滚）
-- =====================================================

/*
-- 1. 删除 shipment_booking 表
DROP TABLE IF EXISTS shipment_booking;

-- 2. 删除 shipment_order 的 booking_id 字段
ALTER TABLE shipment_order DROP COLUMN IF EXISTS booking_id;

-- 3. 删除 shipment_fee 的 booking_id 字段
ALTER TABLE shipment_fee DROP COLUMN IF EXISTS booking_id;

-- 4. 删除 logistics_fee_allocation 的 booking_id 字段
ALTER TABLE logistics_fee_allocation DROP COLUMN IF EXISTS booking_id;

-- 5. 删除索引
DROP INDEX IF EXISTS idx_shipment_booking_customer ON shipment_booking;
DROP INDEX IF EXISTS idx_shipment_booking_status ON shipment_booking;
DROP INDEX IF EXISTS idx_shipment_booking_no ON shipment_booking;
DROP INDEX IF EXISTS idx_shipment_order_booking ON shipment_order;
DROP INDEX IF EXISTS idx_shipment_fee_booking ON shipment_fee;
DROP INDEX IF EXISTS idx_logistics_fee_allocation_booking ON logistics_fee_allocation;
*/