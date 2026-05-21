-- =====================================================
-- 数据库迁移脚本：DELIVERY_BOOKING_SETTLEMENT → LOGISTICS_ACCEPTANCE_SETTLEMENT
-- 生成时间：2026-05-19
-- 说明：更新 payment_request 表中的 biz 字段枚举值
-- =====================================================

-- 更新 payment_request 表中的 biz 字段值
UPDATE payment_request SET biz = 'LOGISTICS_ACCEPTANCE_SETTLEMENT' WHERE biz = 'DELIVERY_BOOKING_SETTLEMENT';
