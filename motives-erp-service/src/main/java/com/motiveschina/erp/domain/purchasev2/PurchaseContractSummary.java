package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_contract_summary")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContractSummary extends AbstractDomainRoot {

    /**
     * 物料采购合同
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    /**
     * 采购数量
     */
    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 采购单价
     */
    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;

    /**
     * 单位标签（非持久化字段，用于展示）
     */
    @Transient
    private String unitLabel;

    /**
     * 采购费用
     */
    @Embedded
    private PurchaseFee contractSummaryFee = PurchaseFee.empty();

    public void calculateFee(BigDecimal taxRate) {
        if (this.quantity == null || this.price == null) {
            this.contractSummaryFee = PurchaseFee.empty();
            return;
        }

        if (this.contractSummaryFee == null) {
            this.contractSummaryFee = PurchaseFee.empty();
        }

        BigDecimal totalAmountWithTax = this.quantity.multiply(this.price);
        this.contractSummaryFee.calculateFromTotalAmountWithTax(totalAmountWithTax, taxRate);
    }

}

