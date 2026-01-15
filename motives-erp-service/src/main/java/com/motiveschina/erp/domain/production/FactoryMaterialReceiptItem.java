package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "factory_material_receipt_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialReceiptItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id", nullable = false)
    private FactoryMaterialReceipt receipt;

    /**
     * 物料采购计划id
     */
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

    public static FactoryMaterialReceiptItem create(FactoryMaterialReceipt receipt, MaterialSchedule schedule) {
        var item = new FactoryMaterialReceiptItem();
        item.receipt = receipt;
        item.scheduleId = schedule.getId();
        item.material = schedule.getMaterial();
        item.supplier = schedule.getSupplier();
        item.receiveQty = schedule.getScheduleQty();
        item.bulkOrderId = schedule.getBulkOrderId();
        item.bulkMaterialId = schedule.getBulkMaterialId();
        return item;
    }

    public FactoryMaterialReceiptItem setReceiveQty(BigDecimal receiveQty) {
        this.receiveQty = receiveQty != null ? receiveQty : BigDecimal.ZERO;
        return this;
    }

    public FactoryMaterialReceiptItem setRemark(String remark) {
        this.remark = remark;
        return this;
    }

}
