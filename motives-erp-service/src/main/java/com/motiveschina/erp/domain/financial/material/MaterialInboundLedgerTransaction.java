package com.motiveschina.erp.domain.financial.material;

import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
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
@Table(name = "material_inbound_ledger_transaction")
public class MaterialInboundLedgerTransaction extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ledger_id")
    private MaterialInboundLedger ledger;

    @Column(name = "biz_type")
    @Enumerated(EnumType.STRING)
    private MaterialInboundBizType bizType;

    @Column(name = "direction")
    @Enumerated(EnumType.STRING)
    private MaterialLedgerDirection direction;

    @Column(name = "change_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal changeQty;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount;

    @Column(name = "business_date")
    private LocalDate businessDate;

    @Column(name = "transaction_time")
    private LocalDateTime transactionTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_item_id")
    private MaterialPurchaseReceiptItem receiptItem;

    @Column(name = "bulk_material_cost_id")
    private Long bulkMaterialCostId;

    @Column(name = "delivery_booking_id")
    private Long deliveryBookingId;

    @Column(name = "delivery_request_id")
    private Long deliveryRequestId;

    @Column(name = "material_shipment_id")
    private Long materialShipmentId;

    public static MaterialInboundLedgerTransaction in(MaterialInboundBizType bizType,
                                                      BigDecimal qty, BigDecimal amount, LocalDate businessDate) {
        var tx = new MaterialInboundLedgerTransaction();
        tx.bizType = bizType;
        tx.direction = MaterialLedgerDirection.IN;
        tx.changeQty = qty != null ? qty.abs() : BigDecimal.ZERO;
        tx.amount = amount != null ? amount.abs() : BigDecimal.ZERO;
        tx.businessDate = businessDate;
        tx.transactionTime = LocalDateTime.now();
        return tx;
    }

    public static MaterialInboundLedgerTransaction out(MaterialInboundBizType bizType,
                                                       BigDecimal qty, BigDecimal amount, LocalDate businessDate) {
        var tx = new MaterialInboundLedgerTransaction();
        tx.bizType = bizType;
        tx.direction = MaterialLedgerDirection.OUT;
        tx.changeQty = qty != null ? qty.abs() : BigDecimal.ZERO;
        tx.amount = amount != null ? amount.abs() : BigDecimal.ZERO;
        tx.businessDate = businessDate;
        tx.transactionTime = LocalDateTime.now();
        return tx;
    }
}
