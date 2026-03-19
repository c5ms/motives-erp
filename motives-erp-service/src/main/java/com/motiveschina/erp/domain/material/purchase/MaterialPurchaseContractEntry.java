package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.material.request.MaterialRequest;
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
import java.time.LocalDate;

// 采购合同条目，汇总具体采购计划，按照物料、供应商、工厂、单价聚合。
@Entity
@Table(name = "material_purchase_contract_entry")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContractEntry extends AbstractDomainRoot {

    // 关联采购合同
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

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

    // 客户款号// 物料供方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 关联大货订单
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    // 关联采购单
    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    // 采购物料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 交货日期
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    // 收货工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    // 采购数量
    @Column(name = "purchase_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseQuantity = BigDecimal.ZERO;

    // 已收货数量
    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    // 已退货数量
    @Column(name = "returned_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal returnedQty = BigDecimal.ZERO;

    // 采购币种
    @Column(name = "currency", length = 10)
    private String currency;

    // 采购单价
    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    // 采购金额 = 单价 x 数量
    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    // 附加费用 = 附加费用合计
    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    // 合同总金额
    @Embedded
    private ContractAmount contractAmount = ContractAmount.empty();

    public static MaterialPurchaseContractEntry create(MaterialPurchaseContract contract, MaterialPurchaseSchedule schedule) {
        var entry = new MaterialPurchaseContractEntry();
        // 初始化除了数量和金额外所有属性
        entry.setContract(contract);
        entry.setRequest(schedule.getRequest());
        entry.setCustomer(schedule.getCustomer());

        entry.setSupplier(schedule.getSupplier());
        entry.setMaterial(schedule.getMaterial());
        entry.setDeliveryDate(schedule.getDeliveryDate());
        entry.setReceiveFactory(schedule.getReceiveFactory());
        entry.setCurrency(schedule.getCurrency());
        entry.setUnitPrice(schedule.getUnitPrice());
        entry.setBulkOrderId(schedule.getBulkOrder() != null ? schedule.getBulkOrder().getId() : null);
        entry.setPurchaseOrderId(schedule.getPurchaseOrder() != null ? schedule.getPurchaseOrder().getId() : null);
        return entry;
    }

    // 是否匹配采购计划
    // 按照物料、供应商、收料工厂、单价聚合
    public boolean isMatch(MaterialPurchaseSchedule schedule) {
        return this.supplier.hasTheSameId(schedule.getSupplier())
            && this.customer.hasTheSameId(schedule.getCustomer())
            && this.material.hasTheSameId(schedule.getMaterial())
            && this.unitPrice.equals(schedule.getUnitPrice());
    }

    // 增加采购数量
    public void merge(MaterialPurchaseSchedule schedule) {
        this.purchaseQuantity = this.purchaseQuantity.add(schedule.getPurchaseQuantity()== null?BigDecimal.ZERO:schedule.getPurchaseQuantity());
        this.extraAmount = this.extraAmount.add(schedule.getExtraAmount());
        this.receivedQty = this.receivedQty.add(schedule.getReceivedQty());
        this.returnedQty = this.returnedQty.add(schedule.getReturnedQty());
        this.tidy();
    }

    // 汇总金额信息
    public void tidy() {
        this.purchaseAmount = this.unitPrice.multiply(this.purchaseQuantity);
        var taxRate = this.contract.getTaxRate();
        var totalAmountWithTax = this.purchaseAmount.add(this.extraAmount);
        this.contractAmount = ContractAmount.create(totalAmountWithTax, taxRate);
    }

}
