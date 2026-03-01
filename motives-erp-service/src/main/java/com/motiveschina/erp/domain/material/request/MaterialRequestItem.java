package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_request_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialRequestItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private MaterialRequest plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "material_consumption")
    private BigDecimal materialConsumption;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "bulk_order_item_id")
    private Long bulkOrderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    public static MaterialRequestItem create(Material material, BigDecimal demandQty) {
        var item = new MaterialRequestItem();
        item.material = material;
        item.supplier = material.getSupplier();
        item.demandQty = demandQty != null && demandQty.compareTo(BigDecimal.ZERO) > 0 ? demandQty : BigDecimal.ZERO;
        return item;
    }

    public MaterialRequestItem setConsumption(BigDecimal consumption) {
        this.materialConsumption = consumption;
        return this;
    }

    public MaterialRequestItem setBulkOrderItemId(Long bulkOrderItemId) {
        this.bulkOrderItemId = bulkOrderItemId;
        return this;
    }

    public MaterialRequestItem setPlan(MaterialRequest plan) {
        this.plan = plan;
        this.bulkMaterialId = plan.getBulkMaterialId();
        this.bulkOrderId = plan.getBulkOrderId();
        this.customer = plan.getCustomer();
        return this;
    }

    public boolean isActive() {
        return this.demandQty != null && this.demandQty.compareTo(BigDecimal.ZERO) > 0;
    }

    public GroupKey buildGroupKey() {
        return new GroupKey(material.getId());
    }


    @Getter
    @EqualsAndHashCode(of = "value")
    public static class GroupKey {
        private final Long materialId;

        private final String value;

        public GroupKey(Long materialId) {
            this.materialId = materialId;
            this.value = String.valueOf(materialId);
        }

    }
}
