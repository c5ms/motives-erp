package com.motiveschina.erp.domain.purchase.order;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.ContractAmount;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 采购单条目
 * <p>
 * 汇总具体采购计划，按照物料、供应商、工厂、单价聚合。
 * </p>
 */
@Entity
@Table(name = "purchase_order_entry")
@Getter
@Setter
@FieldNameConstants
public class PurchaseOrderEntry extends AbstractDomainRoot {

    // ==================== 关联实体 ====================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    // ==================== 数量字段 ====================

    // 采购数量
    @Column(name = "purchase_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseQty = BigDecimal.ZERO;

    // 已结算数量（汇总收料条目 settledQty）
    @Column(name = "settled_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledQty = BigDecimal.ZERO;

    // ==================== 金额字段 ====================

    // 合同单价
    @Column(name = "contract_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractUnitPrice;

    // 采购金额 = 合同单价 × 采购数量
    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    // 附加费用
    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    // 币种
    @Column(name = "currency", length = 10)
    private String currency;

    // 合同总金额（含税/不含税/税额）
    @Embedded
    private ContractAmount contractAmount = ContractAmount.empty();

    // ==================== 状态字段 ====================

    // 是否收料完成（用户手动标记）
    @Column(name = "is_completed", columnDefinition = "boolean default false")
    private Boolean isCompleted = false;

    public static PurchaseOrderEntry create(PurchaseOrder purchaseOrder, PurchaseSchedule schedule) {
        var entry = new PurchaseOrderEntry();
        entry.setPurchaseOrder(purchaseOrder);
        entry.setCustomer(schedule.getCustomer());
        entry.setSupplier(schedule.getSupplier());
        entry.setMaterial(schedule.getMaterial());
        entry.setCurrency(schedule.getCurrency());
        entry.setContractUnitPrice(schedule.getUnitPrice());
        return entry;
    }

    // 是否匹配采购计划（按照物料、单价聚合）
    public boolean isMatch(PurchaseSchedule schedule) {
        return this.material.hasTheSameId(schedule.getMaterial())
            && this.contractUnitPrice.equals(schedule.getUnitPrice());
    }

    // 增加采购数量
    public void merge(PurchaseSchedule schedule) {
        this.purchaseQty = this.purchaseQty.add(schedule.getPurchaseQuantity() == null ? BigDecimal.ZERO : schedule.getPurchaseQuantity());
        this.tidy();
    }

    // 根据收料条目更新汇总字段（事件回放方式）
    public void update(List<MaterialBatch> items) {
        BigDecimal settledQty = BigDecimal.ZERO;

        for (var item : items) {
            settledQty = NumberUtil.add(settledQty, item.getSettledQty());
        }

        this.settledQty = settledQty;
        this.tidy();
    }

    // 汇总金额信息
    public void tidy() {
        this.purchaseAmount = NumberUtil.mul(this.contractUnitPrice, this.purchaseQty);
        var taxRate = this.purchaseOrder.getTaxRate();
        var totalAmountWithTax = this.purchaseAmount.add(this.extraAmount);
        this.contractAmount = ContractAmount.create(totalAmountWithTax, taxRate);
    }


    public boolean isPrepareMaterial() {
        var purpose = this.purchaseOrder.getPurpose();
        return purpose == PurchasePurpose.PREPARE;
    }

}
