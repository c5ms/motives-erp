package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 成衣发票对开记录明细
 * <p>
 * 记录参与对开的物料成本明细，使用关联对象存储物料、供应商、工厂、往来账户信息
 * </p>
 */
@Entity
@Table(name = "garment_invoice_counterpart_item")
@Getter
@Setter
@FieldNameConstants
public class GarmentInvoiceCounterpartItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterpart_id", nullable = false)
    private GarmentInvoiceCounterpart counterpart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_cost_id")
    private BulkMaterialCost materialCost;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name = "material_color", length = 100)
    private String materialColor;

    @Column(name = "contract_no", length = 50)
    private String contractNo;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal qty;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "counterpart_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal counterpartAmount;

    @Column(name = "counterpart_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal counterpartUnitPrice;

    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 设置对开金额，自动计算对开单价
     */
    public void setCounterpartAmountWithCalculation(BigDecimal counterpartAmount) {
        this.counterpartAmount = counterpartAmount;
        calculateCounterpartUnitPrice();
    }

    // 公式：对开单价 = 对开金额 / 数量
    private void calculateCounterpartUnitPrice() {
        if (this.counterpartAmount != null && this.qty != null && this.qty.compareTo(BigDecimal.ZERO) > 0) {
            this.counterpartUnitPrice = this.counterpartAmount.divide(this.qty, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            this.counterpartUnitPrice = BigDecimal.ZERO;
        }
    }

    // 规则：从 BulkMaterialCost 初始化，继承物料、供应商、工厂、往来账户等信息，对开金额默认为消耗金额
    public static GarmentInvoiceCounterpartItem from(BulkMaterialCost mc) {
        var item = new GarmentInvoiceCounterpartItem();
        item.setMaterialCost(mc);
        item.setMaterial(mc.getMaterial());
        item.setSupplier(mc.getSupplier());
        item.setFactory(mc.getFactory());
        item.setCompany(mc.getCompany());
        item.setMaterialColor(mc.getMaterialColor());
        if (mc.getPurchaseOrderNo() != null) {
            item.setContractNo(mc.getPurchaseOrderNo().toString());
        }
        item.setCurrency(mc.getCurrency());
        item.setQty(mc.getConsumeQty());
        item.setUnitPrice(mc.getInvoiceUnitPrice());
        item.setCounterpartAmount(mc.getConsumeAmount());
        item.setCounterpartUnitPrice(mc.getInvoiceUnitPrice());
        return item;
    }
}
