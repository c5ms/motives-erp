package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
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
import java.time.LocalDate;
import java.util.Arrays;

/**
 * 按物料+工厂+单价等维度聚合的打印明细，Manager 计算后 set 入 Contract。
 */
@Entity
@Table(name = "material_purchase_contract_entry")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContractEntry extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_contract_id")
    private MaterialPurchaseContract contract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Embedded
    private ContractAmount amount = ContractAmount.empty();

    public static MaterialPurchaseContractEntry from(MaterialPurchaseContract contract, MaterialPurchase purchase) {
        var entry = new MaterialPurchaseContractEntry();
        entry.setContract(contract);
        entry.setMaterial(purchase.getMaterial());
        entry.setSupplier(purchase.getSupplier());
        entry.setUnitPrice(purchase.getUnitPrice());
        entry.setBulkOrderId(purchase.getBulkOrderId());
        entry.setPurchaseOrderId(purchase.getPurchaseOrderId());
        entry.setQuantity(purchase.getScheduleQty() != null ? purchase.getScheduleQty() : BigDecimal.ZERO);
        entry.setReceiveFactory(purchase.getReceiveFactory());
        entry.setDeliveryDate(purchase.getDeliveryDate());
        var totalAmountWithTax = purchase.getUnitPrice() != null && purchase.getScheduleQty() != null
            ? purchase.getUnitPrice().multiply(purchase.getScheduleQty())
            : BigDecimal.ZERO;
        entry.setAmount(ContractAmount.create(totalAmountWithTax, contract.getTaxRate()));
        return entry;
    }

    public String key() {
        return String.join("-", Arrays.asList(
            String.valueOf(this.bulkOrderId),
            String.valueOf(this.purchaseOrderId),
            String.valueOf(this.material != null ? this.material.getId() : ""),
            String.valueOf(this.receiveFactory != null ? this.receiveFactory.getId() : ""),
            this.unitPrice != null ? this.unitPrice.toString() : ""
        ));
    }

    public MaterialPurchaseContractEntry merge(MaterialPurchaseContractEntry other) {
        if (other == null) {
            return this;
        }
        this.quantity = this.quantity.add(other.quantity != null ? other.quantity : BigDecimal.ZERO);
        var totalAmountWithTax = this.amount.getTotalAmountWithTax()
            .add(other.amount != null && other.amount.getTotalAmountWithTax() != null
                ? other.amount.getTotalAmountWithTax()
                : BigDecimal.ZERO)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        var taxRate = this.contract != null ? this.contract.getTaxRate() : BigDecimal.ZERO;
        this.amount = ContractAmount.create(totalAmountWithTax, taxRate);
        if (this.receiveFactory == null && other.receiveFactory != null) {
            this.receiveFactory = other.receiveFactory;
        }
        if (this.deliveryDate == null || (other.deliveryDate != null && other.deliveryDate.isBefore(this.deliveryDate))) {
            this.deliveryDate = other.deliveryDate;
        }
        return this;
    }

}

