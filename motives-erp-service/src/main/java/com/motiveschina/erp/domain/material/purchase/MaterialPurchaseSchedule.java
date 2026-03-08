package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_purchase_schedule")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseSchedule extends AbstractDomainRoot {

    // 采购申请来源
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private MaterialRequest request;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 物料供方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 关联大货订单
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    // 关联大货物料
    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    // 关联采购单
    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    // 用途 大货采购/客户备料/自主备料/物料销售
    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialRequestPurpose purpose;

    // 采购物料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "is_customer_specified", columnDefinition = "boolean default false")
    private Boolean isCustomerSpecified = false;

    // 计划交货日期
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    // 计划收货工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    // 采购数量
    @Column(name = "purchase_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseQuantity = BigDecimal.ZERO;

    // 有效数量 物料转换率 x 采购数量
    @Column(name = "effective_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal effectiveQty = BigDecimal.ZERO;

    // 已收货数量 根据收料单汇总
    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    // 已退货数量 根据退货单汇总
    @Column(name = "returned_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal returnedQty = BigDecimal.ZERO;

    // 关联采购合同
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    // 采购项状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private MaterialPurchaseScheduleStatus status = MaterialPurchaseScheduleStatus.CONTRACT_PENDING;

    // 采购币种
    @Column(name = "currency", length = 10)
    private String currency;

    // 采购单价
    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    // 采购金额 = 单价 x 数量
    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    // 附加费用 = 附加费用合计
    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    // 合同总金额 含税总额/不含税总额/税额
    @Embedded
    private ContractAmount contractAmount = ContractAmount.empty();

    // 附加费用
    @OneToMany(mappedBy = "purchaseSchedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseFee> purchaseFees = new ArrayList<>();

    // 备注
    @Column(name = "remark", length = 500)
    private String remark;

    // 是否已收货
    @Column(name = "is_received", columnDefinition = "boolean default false")
    private Boolean isReceived = false;

    // 已出运数量（根据物料出运单汇总）
    @Column(name = "shipped_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippedQty = BigDecimal.ZERO;

    // 是否已出运完成
    @Column(name = "is_shipped", columnDefinition = "boolean default false")
    private Boolean isShipped = false;

    // 根据采购申请创建采购项
    public static MaterialPurchaseSchedule create(MaterialRequest request) {
        var purchaseSchedule = new MaterialPurchaseSchedule();
        purchaseSchedule.setRequest(request);
        purchaseSchedule.setBulkOrderId(request.getBulkOrderId());
        purchaseSchedule.setBulkMaterialId(request.getBulkMaterialId());
        purchaseSchedule.setPurchaseOrderId(request.getPurchaseOrderId());
        purchaseSchedule.setCustomer(request.getCustomer());
        purchaseSchedule.setPurpose(request.getPurpose());
        purchaseSchedule.setStyle(request.getStyle());
        purchaseSchedule.setIsCustomerSpecified(Boolean.TRUE.equals(request.getIsCustomerSpecified()));
        purchaseSchedule.tidy();
        return purchaseSchedule;
    }

    // 取消合同关联
    public void clearContract() {
        this.contract = null;
        this.purchaseFees.clear();
    }

    // 整理数据：计算有效数量、采购金额、合同金额等
    @PrePersist
    @PreUpdate
    public void tidy() {

        if (this.material != null) {
            this.supplier = material.getSupplier();
            this.isCustomerSpecified = this.request != null ? this.request.getIsCustomerSpecified() : material.getIsCustomerSpecified();
            this.unitPrice = material.getPrice();
            this.currency = material.getPurchaseCurrency();
            this.effectiveQty = this.purchaseQuantity.multiply(this.material.getConversionRate());
        }

        this.purchaseAmount = this.unitPrice.multiply(this.purchaseQuantity).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        this.extraAmount = this.purchaseFees.stream().map(MaterialPurchaseFee::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        this.status = MaterialPurchaseScheduleStatus.CONTRACT_PENDING;
        this.contractAmount = ContractAmount.empty();

        if (null != this.contract) {
            var taxRate = this.getContract().getTaxRate();
            var totalAmountWithTax = this.purchaseAmount.add(this.extraAmount);
            var contractAmount = ContractAmount.create(totalAmountWithTax, taxRate);
            var scheduleStatus = switch (this.contract.getStatus()) {
                case DRAFT, REVOKED, REVIEW, REFUSE -> MaterialPurchaseScheduleStatus.CONTRACT_DRAFT;
                case EFFECTIVE -> MaterialPurchaseScheduleStatus.CONTRACT_EFFECTIVE;
            };

            this.setContractAmount(contractAmount);
            this.setStatus(scheduleStatus);
        }

    }

    public void removeFee(Long feeId) {
        this.purchaseFees.removeIf(fee -> fee.hasTheSameId(feeId));
        this.tidy();
    }
}
