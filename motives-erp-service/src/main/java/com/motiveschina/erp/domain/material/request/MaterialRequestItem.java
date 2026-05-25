package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.vas.VasBomItem;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItem;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.springframework.lang.NonNull;

import java.math.BigDecimal;

@Entity
@Table(name = "material_request_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialRequestItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private MaterialRequest materialRequest;

    @NonNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "purchase_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseConsumption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_material_id")
    private BulkMaterial bulkMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_item_id")
    private BulkOrderItem bulkOrderItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_item_id")
    private VasBomItem vasBomItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "production_demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productionDemandQty = BigDecimal.ZERO;

    @Column(name = "production_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productionConsumption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_item_id")
    private ProductionScheduleItem productionScheduleItem;

    public static MaterialRequestItem create(Material material, BigDecimal demandQty) {
        var item = new MaterialRequestItem();
        item.material = material;
        item.supplier = material.getSupplier();
        item.demandQty = demandQty != null && demandQty.compareTo(BigDecimal.ZERO) > 0 ? demandQty : BigDecimal.ZERO;
        return item;
    }

    public MaterialRequestItem setMaterialRequest(MaterialRequest materialRequest) {
        this.materialRequest = materialRequest;
        this.bulkMaterial = materialRequest.getBulkMaterial();
        this.bulkOrder = materialRequest.getBulkOrder();
        this.customer = materialRequest.getCustomer();
        return this;
    }

    public boolean isActive() {
        return this.demandQty != null && this.demandQty.compareTo(BigDecimal.ZERO) > 0;
    }
}
