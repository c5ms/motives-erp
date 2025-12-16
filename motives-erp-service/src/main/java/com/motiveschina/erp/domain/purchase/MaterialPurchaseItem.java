package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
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
@Table(name = "material_purchase_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseItem extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "物料采购项状态无效");

    @Column(name = "material_plan_id", nullable = false, length = 20)
    private String materialPlanId;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 物料类别
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", nullable = false, length = 20)
    private MaterialCategory materialCategory;

    /**
     * 物料需求数量
     */
    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    /**
     * 物料采购数量
     */
    @Column(name = "acquired_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal acquiredQty = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id")
    private MaterialPurchaseOrder materialPurchaseOrder;

    /**
     * 物料采购明细
     */
    @OneToMany(mappedBy = "materialPurchaseItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseDetail> details = new ArrayList<>();

    /**
     * 采购费用
     */
    @Embedded
    private MaterialPurchaseFee materialPurchaseItemFee = MaterialPurchaseFee.empty();

    /**
     * 根据明细计算采购数量、含税总金额、不含税总金额、税额
     * @param taxRate 税率（百分比，如13表示13%）
     */
    public void calculateFromDetails(BigDecimal taxRate) {
        if (details == null || details.isEmpty()) {
            this.acquiredQty = BigDecimal.ZERO;
            this.materialPurchaseItemFee = MaterialPurchaseFee.empty();
            return;
        }

        // 计算采购数量：明细数量求和
        this.acquiredQty = details.stream()
            .map(MaterialPurchaseDetail::getQuantity)
            .filter(qty -> qty != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算含税总金额：明细数量*单价求和
        BigDecimal totalAmountWithTax = details.stream()
            .map(detail -> {
                BigDecimal qty = detail.getQuantity() != null ? detail.getQuantity() : BigDecimal.ZERO;
                BigDecimal price = detail.getPrice() != null ? detail.getPrice() : BigDecimal.ZERO;
                return qty.multiply(price);
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算不含税总金额：含税总金额 / (1 + 税率/100)
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal taxAmount = BigDecimal.ZERO;
        if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP));
            totalAmount = totalAmountWithTax.divide(divisor, DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
            taxAmount = totalAmountWithTax.subtract(totalAmount);
        } else {
            totalAmount = totalAmountWithTax;
            taxAmount = BigDecimal.ZERO;
        }

        // 更新费用
        this.materialPurchaseItemFee.setTotalAmountWithTax(totalAmountWithTax);
        this.materialPurchaseItemFee.setTotalAmount(totalAmount);
        this.materialPurchaseItemFee.setTaxAmount(taxAmount);
    }

}
