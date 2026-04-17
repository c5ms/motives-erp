package com.motiveschina.erp.domain.production.material;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.vas.VasBomItem;
import com.motiveschina.erp.domain.inventory.transaction.StockTransaction;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionType;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "production_material_request",
        indexes = @Index(name = "idx_request_return", columnList = "return_id"))
@Getter
@Setter
@FieldNameConstants
public class ProductionMaterialRequest extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private ProductionSchedule schedule;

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

    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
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

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionMaterialRequestItem> items = new ArrayList<>();

    public ProductionMaterialRequest setItems(List<ProductionMaterialRequestItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setRequest(this));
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
            this.actualConsumeQty = receivedQty.subtract(actualRemainQty);
        }
    }
}
