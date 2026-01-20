package com.motiveschina.erp.domain.purchase.receipt;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.purchase.plan.MaterialSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_receipt_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialReceiptItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id", nullable = false)
    private MaterialReceipt receipt;

    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "receive_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receiveQty = BigDecimal.ZERO;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "remark", length = 500)
    private String remark;

    public static MaterialReceiptItem create(MaterialReceipt receipt, MaterialSchedule schedule) {
        var item = new MaterialReceiptItem();
        item.receipt = receipt;
        item.scheduleId = schedule.getId();
        item.material = schedule.getMaterial();
        item.supplier = schedule.getSupplier();
        var scheduleQty = schedule.getScheduleQty() != null ? schedule.getScheduleQty() : BigDecimal.ZERO;
        var rate = schedule.getMaterial() != null && schedule.getMaterial().getConversionRate() != null
            ? schedule.getMaterial().getConversionRate()
            : BigDecimal.ONE;
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            rate = BigDecimal.ONE;
        }
        item.receiveQty = scheduleQty.multiply(rate);
        item.bulkOrderId = schedule.getBulkOrderId();
        item.bulkMaterialId = schedule.getBulkMaterialId();
        return item;
    }

    public MaterialReceiptItem setReceiveQty(BigDecimal receiveQty) {
        this.receiveQty = receiveQty != null ? receiveQty : BigDecimal.ZERO;
        return this;
    }

    public MaterialReceiptItem setRemark(String remark) {
        this.remark = remark;
        return this;
    }

}
