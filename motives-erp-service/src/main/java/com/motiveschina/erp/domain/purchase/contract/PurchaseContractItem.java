package com.motiveschina.erp.domain.purchase.contract;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_contract_item")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContractItem extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同项状态无效");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "preparation_id")
    private Long preparationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @OneToMany(mappedBy = "purchaseContractItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractItemFee> fees = new ArrayList<>();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @Embedded
    private PurchaseContractAmount amount = PurchaseContractAmount.empty();

    public void tidy() {
        this.extraAmount = this.fees
            .stream()
            .map(PurchaseContractItemFee::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var totalAmountWithTax = this.purchaseAmount.add(this.extraAmount);
        this.amount = PurchaseContractAmount.create(totalAmountWithTax, this.getPurchaseContract().getTaxRate());
    }

}

