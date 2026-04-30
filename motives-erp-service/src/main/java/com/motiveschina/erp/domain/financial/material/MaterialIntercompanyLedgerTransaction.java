package com.motiveschina.erp.domain.financial.material;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "material_intercompany_ledger_transaction")
public class MaterialIntercompanyLedgerTransaction extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ledger_id")
    private MaterialIntercompanyLedger ledger;

    @Column(name = "direction")
    @Enumerated(EnumType.STRING)
    private MaterialLedgerDirection direction;

    @Column(name = "biz_type")
    @Enumerated(EnumType.STRING)
    private MaterialIntercompanyBizType bizType;

    @Column(name = "qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal qty;

    @Column(name = "original_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal originalAmount;

    @Column(name = "markup_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal markupAmount;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "business_date")
    private LocalDate businessDate;

    @Column(name = "transaction_time")
    private LocalDateTime transactionTime;

    @Column(name = "target_company_id")
    private Long targetCompanyId;

    @Column(name = "delivery_request_id")
    private Long deliveryRequestId;

    @Column(name = "material_shipment_id")
    private Long materialShipmentId;

    @Column(name = "bulk_material_cost_id")
    private Long bulkMaterialCostId;

    public static MaterialIntercompanyLedgerTransaction in(MaterialIntercompanyBizType bizType,
                                                           BigDecimal qty, BigDecimal originalAmount, BigDecimal markupAmount, LocalDate businessDate) {
        var tx = new MaterialIntercompanyLedgerTransaction();
        tx.bizType = bizType;
        tx.direction = MaterialLedgerDirection.IN;
        tx.qty = qty != null ? qty.abs() : BigDecimal.ZERO;
        tx.originalAmount = originalAmount != null ? originalAmount : BigDecimal.ZERO;
        tx.markupAmount = markupAmount != null ? markupAmount : BigDecimal.ZERO;
        tx.totalAmount = NumberUtil.add(tx.originalAmount, tx.markupAmount);
        tx.businessDate = businessDate;
        tx.transactionTime = LocalDateTime.now();
        return tx;
    }

    public static MaterialIntercompanyLedgerTransaction out(MaterialIntercompanyBizType bizType,
                                                            BigDecimal qty, BigDecimal originalAmount, BigDecimal markupAmount, LocalDate businessDate) {
        var tx = new MaterialIntercompanyLedgerTransaction();
        tx.bizType = bizType;
        tx.direction = MaterialLedgerDirection.OUT;
        tx.qty = qty != null ? qty.abs() : BigDecimal.ZERO;
        tx.originalAmount = originalAmount != null ? originalAmount : BigDecimal.ZERO;
        tx.markupAmount = markupAmount != null ? markupAmount : BigDecimal.ZERO;
        tx.totalAmount = NumberUtil.add(tx.originalAmount, tx.markupAmount);
        tx.businessDate = businessDate;
        tx.transactionTime = LocalDateTime.now();
        return tx;
    }
}
