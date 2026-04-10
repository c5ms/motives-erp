-- 结算付款申请：本单核销的预付抵扣合计
ALTER TABLE payment_request
    ADD COLUMN advance_offset_total_amount DECIMAL(18, 8) NULL COMMENT '结算付款申请本单预付款抵扣合计';

-- 预付款申请：已被各结算付款单核销的合计、剩余可抵扣（以付款申请为准，不依赖合同表）
ALTER TABLE payment_request
    ADD COLUMN advance_consumed_amount DECIMAL(18, 8) NULL COMMENT '预付款申请已被核销抵扣的合计';
ALTER TABLE payment_request
    ADD COLUMN advance_remaining_amount DECIMAL(18, 8) NULL COMMENT '预付款申请剩余可抵扣金额';

-- 回填：结算单付款申请的抵扣合计
UPDATE payment_request pr
SET advance_offset_total_amount = (
    SELECT COALESCE(SUM(o.amount), 0)
    FROM payment_request_advance_offset o
    WHERE o.settlement_payment_request_id = pr.id
)
WHERE pr.biz IN ('PURCHASE', 'PRODUCTION');

-- 回填：预付款申请的已核销、剩余（仅已付款的预付款单）
UPDATE payment_request pr
    LEFT JOIN (
        SELECT advance_payment_request_id AS aid, COALESCE(SUM(amount), 0) AS consumed
        FROM payment_request_advance_offset
        GROUP BY advance_payment_request_id
    ) x ON x.aid = pr.id
SET advance_consumed_amount = COALESCE(x.consumed, 0),
    advance_remaining_amount = GREATEST(COALESCE(pr.total_amount, 0) - COALESCE(x.consumed, 0), 0)
WHERE pr.biz IN ('PURCHASE_ADVANCE', 'PRODUCTION_ADVANCE')
  AND pr.status = 'PAID';
