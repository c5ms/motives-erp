package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.Locale;

@Entity
@Table(name = "material_plan_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private MaterialPlan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "material_color")
    private String materialColor;

    @Column(name = "material_size")
    private String materialSize;

    @Column(name = "material_loss_rate")
    private BigDecimal materialLossRate;

    @Column(name = "material_consumption")
    private BigDecimal materialConsumption;

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @Column(name = "bulk_material_id", nullable = false)
    private Long bulkMaterialId;

    @Column(name = "bulk_order_item_id", nullable = false)
    private Long bulkOrderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no")
    private String styleNo;

    public static MaterialPlanItem create(Material material, String materialColor, String materialSize, BigDecimal demandQty) {
        var item = new MaterialPlanItem();
        item.material = material;
        item.supplier = material.getSupplier();
        item.demandQty = demandQty != null && demandQty.compareTo(BigDecimal.ZERO) > 0 ? demandQty : BigDecimal.ZERO;
        item.materialSize = DomainUtils.normalizeSize(materialSize);
        item.materialColor = DomainUtils.normalizeColor(materialColor);
        return item;
    }

    public MaterialPlanItem setConsumptionAndLoss(BigDecimal consumption, BigDecimal lossRate) {
        this.materialConsumption = consumption;
        this.materialLossRate = lossRate;
        return this;
    }

    public MaterialPlanItem setBulkOrderItemId(Long bulkOrderItemId) {
        this.bulkOrderItemId = bulkOrderItemId;
        return this;
    }

    public MaterialPlanItem setPlan(MaterialPlan plan) {
        this.plan = plan;
        this.bulkMaterialId = plan.getBulkMaterialId();
        this.bulkOrderId = plan.getBulkOrderId();
        this.customer = plan.getCustomer();
        this.styleNo = plan.getStyleNo();
        return this;
    }

    public boolean isActive() {
        return this.demandQty != null && this.demandQty.compareTo(BigDecimal.ZERO) > 0;
    }

    public GroupKey buildGroupKey() {
        return new GroupKey(material.getId(), materialColor, materialSize);
    }


    @Getter
    @EqualsAndHashCode(of = "value")
    public static class GroupKey{
        private final Long materialId;
        private final String materialColor;
        private final String materialSize;

        private final String value;

        public GroupKey(Long materialId, String materialColor, String materialSize) {
            this.materialId = materialId;
            this.materialColor = materialColor;
            this.materialSize = materialSize;
            // 忽略大小写进行分组
            this.value = String.format(Locale.US, "%s_%s_%s", materialId, materialColor.toLowerCase(Locale.ROOT), materialSize.toLowerCase(Locale.ROOT));
        }

    }
}
