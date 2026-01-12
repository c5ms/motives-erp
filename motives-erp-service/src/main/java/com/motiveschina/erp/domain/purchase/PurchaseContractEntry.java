package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Arrays;

@Entity
@Table(name = "purchase_contract_entry")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContractEntry extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "material_color", length = 50)
    private String materialColor;

    @Column(name = "material_size", length = 50)
    private String materialSize;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Embedded
    private PurchaseContractAmount amount = PurchaseContractAmount.empty();

    public static PurchaseContractEntry fromSchedule(PurchaseContract contract, MaterialSchedule schedule) {
        var entry = new PurchaseContractEntry();
        entry.setPurchaseContract(contract);
        entry.setMaterial(schedule.getMaterial());
        entry.setSupplier(schedule.getSupplier());
        entry.setMaterialColor(schedule.getMaterialColor());
        entry.setMaterialSize(schedule.getMaterialSize());
        entry.setUnitPrice(schedule.getUnitPrice());
        entry.setBulkOrderId(schedule.getBulkOrderId());
        entry.setQuantity(schedule.getScheduleQty() != null ? schedule.getScheduleQty() : BigDecimal.ZERO);
        entry.setReceiveFactory(schedule.getReceiveFactory());
        entry.setDeliveryDate(schedule.getDeliveryDate());
        var totalAmountWithTax = schedule.getUnitPrice() != null && schedule.getScheduleQty() != null
            ? schedule.getUnitPrice().multiply(schedule.getScheduleQty())
            : BigDecimal.ZERO;
        entry.setAmount(PurchaseContractAmount.create(totalAmountWithTax, contract.getTaxRate()));
        return entry;
    }

    public String key() {
        return String.join("-", Arrays.asList(
            String.valueOf(this.bulkOrderId),
            String.valueOf(this.material != null ? this.material.getId() : ""),
            String.valueOf(this.supplier != null ? this.supplier.getId() : ""),
            String.valueOf(this.receiveFactory != null ? this.receiveFactory.getId() : ""),
            this.materialColor != null ? DomainUtils.normalizeColor(this.materialColor) : "",
            this.materialSize != null ? DomainUtils.normalizeSize(this.materialSize) : "",
            this.unitPrice != null ? this.unitPrice.toString() : ""
        ));
    }

    public PurchaseContractEntry merge(PurchaseContractEntry other) {
        if (other == null) {
            return this;
        }
        this.quantity = this.quantity.add(other.quantity != null ? other.quantity : BigDecimal.ZERO);
        var totalAmountWithTax = this.amount.getTotalAmountWithTax()
            .add(other.amount != null && other.amount.getTotalAmountWithTax() != null
                ? other.amount.getTotalAmountWithTax()
                : BigDecimal.ZERO)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        var taxRate = this.purchaseContract != null ? this.purchaseContract.getTaxRate() : BigDecimal.ZERO;
        this.amount = PurchaseContractAmount.create(totalAmountWithTax, taxRate);
        if (this.receiveFactory == null && other.receiveFactory != null) {
            this.receiveFactory = other.receiveFactory;
        }
        if (this.deliveryDate == null || (other.deliveryDate != null && other.deliveryDate.isBefore(this.deliveryDate))) {
            this.deliveryDate = other.deliveryDate;
        }
        return this;
    }

}

