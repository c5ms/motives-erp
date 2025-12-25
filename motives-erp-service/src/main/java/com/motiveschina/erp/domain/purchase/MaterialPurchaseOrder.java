package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.purchasev2.PurchasePurpose;
import com.motiveschina.erp.domain.purchasev2.PurchaseType;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_purchase_order")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseOrder extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购单状态无效");
    public static final ErrorCode HAS_UNSUBMITTED_OTHER_FEES = SimpleErrorCode.of("HAS_UNSUBMITTED_OTHER_FEES", "存在未提交的其他费用，不能提交采购单");

    /**
     * 编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 供应商
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    /**
     * 交期
     */
    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    /**
     * 款号
     */
    @Column(name = "style_no", length = 50)
    private String styleNo;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 税率
     */
    @Column(name = "tax_rate", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    /**
     * 币种
     */
    @Column(name = "currency", nullable = false, length = 50)
    private String currency;

    /**
     * 采购类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_type", nullable = false, length = 20)
    private PurchaseType purchaseType;

    /**
     * 物料类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", nullable = false, length = 20)
    private MaterialCategory materialCategory;

    /**
     * 采购需求数量
     */
    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 采购目的
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 20)
    private PurchasePurpose purpose;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialPurchaseOrderStatus status = MaterialPurchaseOrderStatus.DRAFT;

    /**
     * 采购项
     */
    @OneToMany(mappedBy = "materialPurchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseItem> items = new ArrayList<>();

    /**
     * 采购合同
     */
    @OneToOne(mappedBy = "materialPurchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private MaterialPurchaseContract materialPurchaseContract = new MaterialPurchaseContract();

    /**
     * 采购费用
     */
    @Embedded
    private MaterialPurchaseFee materialPurchaseOrderFee = MaterialPurchaseFee.empty();

    /**
     * 其他费用集合
     */
    @OneToMany(mappedBy = "materialPurchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseOtherFee> otherFees = new ArrayList<>();

    /**
     * 提交采购单
     */
    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseOrderStatus.DRAFT, INVALID_STATUS);
        this.status = MaterialPurchaseOrderStatus.EFFECTIVE;
    }

    /**
     * 撤销采购单
     */
    public void revoke() {
        AssertionUtils.must(this.status == MaterialPurchaseOrderStatus.EFFECTIVE, INVALID_STATUS);
        if (this.materialPurchaseContract != null && this.materialPurchaseContract.getStatus() == MaterialPurchaseContractStatus.EFFECTIVE) {
            throw new IllegalStateException("已提交合同的物料采购单不能撤销");
        }
        this.status = MaterialPurchaseOrderStatus.DRAFT;
    }

    /**
     * 同步费用到采购合同
     */
    public void syncFeeToContract() {
        if (this.materialPurchaseContract != null && this.materialPurchaseOrderFee != null) {
            var contractFee = this.materialPurchaseContract.getMaterialPurchaseOrderFee();
            if (contractFee == null) {
                contractFee = MaterialPurchaseFee.empty();
                this.materialPurchaseContract.setMaterialPurchaseOrderFee(contractFee);
            }
            contractFee.setTotalAmountWithTax(this.materialPurchaseOrderFee.getTotalAmountWithTax());
            contractFee.setTotalAmount(this.materialPurchaseOrderFee.getTotalAmount());
            contractFee.setTaxAmount(this.materialPurchaseOrderFee.getTaxAmount());
        }
    }

    /**
     * 根据采购项目重新计算采购数量和费用
     */
    public void calculateFromItems() {
        if (this.items == null || this.items.isEmpty()) {
            this.quantity = BigDecimal.ZERO;
            this.materialPurchaseOrderFee = MaterialPurchaseFee.empty();
        } else {
            // 计算采购数量：所有采购项目的数量求和
            this.quantity = this.items.stream()
                .map(MaterialPurchaseItem::getQuantity)
                .filter(qty -> qty != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 计算费用：所有采购项目的费用求和
            BigDecimal totalAmountWithTax = this.items.stream()
                .map(item -> item.getMaterialPurchaseItemFee() != null
                    ? item.getMaterialPurchaseItemFee().getTotalAmountWithTax()
                    : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalAmount = this.items.stream()
                .map(item -> item.getMaterialPurchaseItemFee() != null
                    ? item.getMaterialPurchaseItemFee().getTotalAmount()
                    : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal taxAmount = this.items.stream()
                .map(item -> item.getMaterialPurchaseItemFee() != null
                    ? item.getMaterialPurchaseItemFee().getTaxAmount()
                    : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 更新费用
            if (this.materialPurchaseOrderFee == null) {
                this.materialPurchaseOrderFee = MaterialPurchaseFee.empty();
            }
            this.materialPurchaseOrderFee.setTotalAmountWithTax(totalAmountWithTax);
            this.materialPurchaseOrderFee.setTotalAmount(totalAmount);
            this.materialPurchaseOrderFee.setTaxAmount(taxAmount);
        }

        // 计算其他费用合计（只计算已提交的其他费用）
        BigDecimal otherFeeTotal = BigDecimal.ZERO;
        if (this.otherFees != null && !this.otherFees.isEmpty()) {
            otherFeeTotal = this.otherFees.stream()
                .filter(fee -> fee.getStatus() == MaterialPurchaseOtherFeeStatus.EFFECTIVE)
                .map(fee -> fee.getOtherFee() != null ? fee.getOtherFee() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        // 将其他费用加到含税总金额、不含税总金额和税额中
        if (this.materialPurchaseOrderFee == null) {
            this.materialPurchaseOrderFee = MaterialPurchaseFee.empty();
        }
        BigDecimal currentTotalAmountWithTax = this.materialPurchaseOrderFee.getTotalAmountWithTax() != null
            ? this.materialPurchaseOrderFee.getTotalAmountWithTax()
            : BigDecimal.ZERO;
        BigDecimal currentTotalAmount = this.materialPurchaseOrderFee.getTotalAmount() != null
            ? this.materialPurchaseOrderFee.getTotalAmount()
            : BigDecimal.ZERO;
        BigDecimal currentTaxAmount = this.materialPurchaseOrderFee.getTaxAmount() != null
            ? this.materialPurchaseOrderFee.getTaxAmount()
            : BigDecimal.ZERO;

        // 其他费用作为含税金额，需要按税率拆分
        if (otherFeeTotal.compareTo(BigDecimal.ZERO) > 0 && this.taxRate != null && this.taxRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal divisor = BigDecimal.ONE.add(this.taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP));
            BigDecimal otherFeeTotalAmount = otherFeeTotal.divide(divisor, DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
            BigDecimal otherFeeTaxAmount = otherFeeTotal.subtract(otherFeeTotalAmount);
            currentTotalAmount = currentTotalAmount.add(otherFeeTotalAmount);
            currentTaxAmount = currentTaxAmount.add(otherFeeTaxAmount);
        } else {
            currentTotalAmount = currentTotalAmount.add(otherFeeTotal);
        }
        currentTotalAmountWithTax = currentTotalAmountWithTax.add(otherFeeTotal);

        this.materialPurchaseOrderFee.setTotalAmountWithTax(currentTotalAmountWithTax);
        this.materialPurchaseOrderFee.setTotalAmount(currentTotalAmount);
        this.materialPurchaseOrderFee.setTaxAmount(currentTaxAmount);
    }

}
