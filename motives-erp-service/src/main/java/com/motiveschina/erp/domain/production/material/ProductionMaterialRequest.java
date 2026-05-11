package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.vas.VasBomItem;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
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
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 生产物料需求（生产维度）
 * <p>
 * 业务定位：排产层面的物料需求汇总，用于工厂发料和核料管理。
 * 由排产确认自动生成，支持发料跟踪和核料计算。
 * </p>
 */
@Entity
@Table(name = "production_material_request",
        indexes = @Index(name = "idx_request_return", columnList = "return_id"))
@Getter
@Setter
@FieldNameConstants
public class ProductionMaterialRequest extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_bom_id")
    private BulkBom bulkBom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_material_id")
    private BulkMaterial bulkMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_item_id")
    private VasBomItem vasBomItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Column(name = "production_demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productionDemandQty = BigDecimal.ZERO;

    @Column(name = "purchase_demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseDemandQty = BigDecimal.ZERO;

    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    @Column(name = "is_ready", columnDefinition = "boolean default false")
    private Boolean isReady = false;

    // ==================== 核料字段 ====================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_id")
    private ProductionMaterialReturn returnDoc;

    @Column(name = "actual_remain_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualRemainQty;

    @Column(name = "actual_consume_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualConsumeQty;

    @Column(name = "expected_consume_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedConsumeQty;

    @Column(name = "expected_remain_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedRemainQty;

    @Column(name = "return_time")
    private LocalDateTime returnTime;

    @Column(name = "return_by")
    private Long returnBy;

    @Column(name = "business_remark", length = 500)
    private String businessRemark;

    @Column(name = "factory_remark", length = 500)
    private String factoryRemark;

    // ==================== 子实体 ====================

    @OneToMany(mappedBy = "productionMaterialRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionMaterialRequestItem> items = new ArrayList<>();

    public ProductionMaterialRequest setItems(List<ProductionMaterialRequestItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setProductionMaterialRequest(this));
        this.tidy();
        return this;
    }

    public boolean isEmpty() {
        return this.productionDemandQty.compareTo(BigDecimal.ZERO) <= 0 || CollectionUtils.isEmpty(this.items);
    }

    public void clear() {
        this.items.clear();
        this.tidy();
    }

    public void tidy() {
        var activeItems = this.items.stream()
            .filter(ProductionMaterialRequestItem::isActive)
            .toList();

        this.productionDemandQty = activeItems.stream()
            .map(ProductionMaterialRequestItem::getDemandQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.purchaseDemandQty = activeItems.stream()
            .map(ProductionMaterialRequestItem::getPurchaseDemandQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void tidyReturn() {
        if (receivedQty != null && actualRemainQty != null) {
            var conversionRate = material != null ? material.getConversionRate() : null;

            if (conversionRate != null && conversionRate.compareTo(BigDecimal.ZERO) > 0) {
                // 公式：receivedQty（基本单位）转换为采购单位后，再减去actualRemainQty（采购单位）
                var receivedQtyInPurchaseUnit = receivedQty.divide(conversionRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                this.actualConsumeQty = receivedQtyInPurchaseUnit.subtract(actualRemainQty);
            } else {
                // 换算率无效时，直接相减（单位相同）
                this.actualConsumeQty = receivedQty.subtract(actualRemainQty);
            }
        }
    }
}
