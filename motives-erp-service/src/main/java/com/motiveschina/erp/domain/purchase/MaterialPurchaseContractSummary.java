package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_purchase_contract_summary")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContractSummary extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同汇总状态无效");

    /**
     * 物料采购单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id", nullable = false)
    private MaterialPurchaseOrder materialPurchaseOrder;

    /**
     * 物料采购合同
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_contract_id", nullable = false)
    private MaterialPurchaseContract materialPurchaseContract;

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
    private MaterialPurchaseFee contractSummaryFee = MaterialPurchaseFee.empty();

    public void calculateFee(BigDecimal taxRate) {
        if (this.quantity == null || this.price == null) {
            this.contractSummaryFee = MaterialPurchaseFee.empty();
            return;
        }

        if (this.contractSummaryFee == null) {
            this.contractSummaryFee = MaterialPurchaseFee.empty();
        }

        BigDecimal totalAmountWithTax = this.quantity.multiply(this.price);
        this.contractSummaryFee.calculateFromTotalAmountWithTax(totalAmountWithTax, taxRate);
    }

}

