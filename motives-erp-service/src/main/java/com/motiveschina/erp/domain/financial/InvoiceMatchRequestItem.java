package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "invoice_match_request_item")
@Getter
@Setter
@FieldNameConstants
public class InvoiceMatchRequestItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private InvoiceMatchRequest request;

    /** 结算项 ID（settlement_request_item.id） */
    @Column(name = "settlement_item_id")
    private Long settlementItemId;

    /** 对应发票 ID */
    @Column(name = "invoice_id")
    private Long invoiceId;

    /** 入库匹配的发票单价 */
    @Column(name = "match_price", precision = DomainConstants.DECIMAL_PRECISION, scale = 14)
    private BigDecimal matchPrice = BigDecimal.ZERO;

    /** 入库匹配发票数量 */
    @Column(name = "match_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal matchQty = BigDecimal.ZERO;

    /** 入库匹配发票金额 */
    @Column(name = "match_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal matchAmount = BigDecimal.ZERO;

    /** 扣款类型 */
    @Column(name = "deduction_type", length = 50)
    private String deductionType;

    /** 扣款说明 */
    @Column(name = "deduction_remark", length = 500)
    private String deductionRemark;

    /** 扣款金额 */
    @Column(name = "deduction_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal deductionAmount = BigDecimal.ZERO;
}
