-- 结算付款申请下：各结算单分摊到的预付款抵扣金额（保存抵扣时写入，与 advance_offset 按合同池比例一致）
CREATE TABLE payment_request_settlement_offset (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    settlement_payment_request_id BIGINT NOT NULL COMMENT '结算类付款申请 ID',
    settlement_type VARCHAR(30) NOT NULL COMMENT 'MATERIAL_PURCHASE | PRODUCTION',
    settlement_id BIGINT NOT NULL COMMENT '结算单 ID',
    contract_id BIGINT NOT NULL COMMENT '合同 ID（汇总用）',
    offset_amount DECIMAL(18, 8) NOT NULL COMMENT '本单在该付款申请下分摊的抵扣金额',
    UNIQUE KEY uk_pr_settlement (settlement_payment_request_id, settlement_type, settlement_id),
    KEY idx_pr_contract (settlement_payment_request_id, contract_id)
) COMMENT '付款申请-结算单抵扣分摊';
