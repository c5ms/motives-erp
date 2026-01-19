package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "factory_material_remainder")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialRemainder extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id", nullable = false)
    private ProductionSchedule productionSchedule;

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    /**
     * 业务情况说明
     */
    @Column(name = "business_description", length = 500)
    private String businessDescription;

    /**
     * 工厂情况说明
     */
    @Column(name = "factory_description", length = 500)
    private String factoryDescription;


    @Embedded
    private FactoryMaterialRemainderQty qty;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FactoryMaterialRemainderStatus status = FactoryMaterialRemainderStatus.PENDING;

    @OneToMany(mappedBy = "factoryMaterialRemainder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FactoryMaterialRemainderItem> items = new ArrayList<>();

    public static FactoryMaterialRemainder create(Factory factory, ProductionSchedule productionSchedule, Material material) {
        var remainder = new FactoryMaterialRemainder();
        remainder.factory = factory;
        remainder.productionSchedule = productionSchedule;
        remainder.bulkOrderId = productionSchedule.getBulkOrderId();
        remainder.material = material;
        return remainder;
    }

    public boolean isCompleted() {
        return this.items != null && !this.items.isEmpty();
    }

    public void setItems(List<FactoryMaterialRemainderItem> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
            this.items.forEach(item -> item.setFactoryMaterialRemainder(this));
            this.calculateReceiveQty();
        }
    }

    private void calculateReceiveQty() {
        if (this.qty == null) {
            this.qty = new FactoryMaterialRemainderQty();
        }
        this.qty.setReceiveQty(this.items.stream()
            .map(factoryMaterialRemainderItem -> factoryMaterialRemainderItem.getQty().getReceiveQty())
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    public void calculateConsumeAndRemainQty(BigDecimal materialConsumption) {
        if (this.qty == null) {
            this.qty = new FactoryMaterialRemainderQty();
        }
        var productionQty = this.productionSchedule != null && this.productionSchedule.getQuantity() != null
            ? BigDecimal.valueOf(this.productionSchedule.getQuantity())
            : BigDecimal.ZERO;
        var consumption = materialConsumption != null ? materialConsumption : BigDecimal.ZERO;
        var totalConsumeQty = productionQty.multiply(consumption);
        this.qty.setConsumeQty(totalConsumeQty);
        
        var sortedItems = this.items.stream()
            .sorted((a, b) -> Long.compare(a.getInventoryId(), b.getInventoryId()))
            .toList();
        
        var remainingConsumeQty = totalConsumeQty;
        for (var item : sortedItems) {
            if (item.getQty() == null) {
                item.setQty(new FactoryMaterialRemainderQty());
                item.getQty().setReceiveQty(BigDecimal.ZERO);
            }
            var itemReceiveQty = item.getQty().getReceiveQty() != null ? item.getQty().getReceiveQty() : BigDecimal.ZERO;
            var itemConsumeQty = remainingConsumeQty.compareTo(BigDecimal.ZERO) > 0
                ? (itemReceiveQty.compareTo(remainingConsumeQty) <= 0 ? itemReceiveQty : remainingConsumeQty)
                : BigDecimal.ZERO;
            var itemRemainQty = itemReceiveQty.subtract(itemConsumeQty);
            item.getQty().setConsumeQty(itemConsumeQty);
            item.getQty().setRemainQty(itemRemainQty);
            remainingConsumeQty = remainingConsumeQty.subtract(itemConsumeQty);
        }
        
        var receiveQty = this.qty.getReceiveQty() != null ? this.qty.getReceiveQty() : BigDecimal.ZERO;
        var remainQty = receiveQty.subtract(totalConsumeQty);
        this.qty.setRemainQty(remainQty);
    }

    public void removeItem(Long itemId) {
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> {
                this.items.remove(i);
                this.calculateReceiveQty();
            });
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }

    public BigDecimal getReceiveQty() {
        return this.qty != null ? this.qty.getReceiveQty() : null;
    }

    public void submit() {
        this.status = FactoryMaterialRemainderStatus.COMPLETED;
    }

    public FactoryMaterialRemainder withBusinessDescription(String businessDescription) {
        this.businessDescription = businessDescription;
        return this;
    }

    public FactoryMaterialRemainder withFactoryDescription(String factoryDescription) {
        this.factoryDescription = factoryDescription;
        return this;
    }

    public FactoryMaterialRemainder withActualBaseUnitQty(BigDecimal actualBaseUnitQty) {
        if (this.qty == null) {
            this.qty = new FactoryMaterialRemainderQty();
        }
        this.qty.setActualBaseUnitQty(actualBaseUnitQty);
        if (this.material != null && this.material.getConversionRate() != null && this.material.getConversionRate().compareTo(BigDecimal.ZERO) > 0) {
            if (actualBaseUnitQty != null) {
                var actualPurchaseUnitQty = actualBaseUnitQty.divide(this.material.getConversionRate(), 8, java.math.RoundingMode.HALF_UP);
                this.qty.setActualPurchaseUnitQty(actualPurchaseUnitQty);
            }
        }
        distributeActualQtyToItems();
        return this;
    }

    public FactoryMaterialRemainder withActualPurchaseUnitQty(BigDecimal actualPurchaseUnitQty) {
        if (this.qty == null) {
            this.qty = new FactoryMaterialRemainderQty();
        }
        this.qty.setActualPurchaseUnitQty(actualPurchaseUnitQty);
        if (this.material != null && this.material.getConversionRate() != null && this.material.getConversionRate().compareTo(BigDecimal.ZERO) > 0) {
            if (actualPurchaseUnitQty != null) {
                var actualBaseUnitQty = actualPurchaseUnitQty.multiply(this.material.getConversionRate());
                this.qty.setActualBaseUnitQty(actualBaseUnitQty);
            }
        }
        distributeActualQtyToItems();
        return this;
    }

    private void distributeActualQtyToItems() {
        if (this.items == null || this.items.isEmpty() || this.material == null) {
            return;
        }
        var totalActualBaseUnitQty = this.qty != null && this.qty.getActualBaseUnitQty() != null
            ? this.qty.getActualBaseUnitQty()
            : BigDecimal.ZERO;
        var totalActualPurchaseUnitQty = this.qty != null && this.qty.getActualPurchaseUnitQty() != null
            ? this.qty.getActualPurchaseUnitQty()
            : BigDecimal.ZERO;
        
        var conversionRate = this.material.getConversionRate() != null && this.material.getConversionRate().compareTo(BigDecimal.ZERO) > 0
            ? this.material.getConversionRate()
            : BigDecimal.ONE;
        
        if (totalActualBaseUnitQty.compareTo(BigDecimal.ZERO) == 0 && totalActualPurchaseUnitQty.compareTo(BigDecimal.ZERO) == 0) {
            for (var item : this.items) {
                if (item.getQty() == null) {
                    item.setQty(new FactoryMaterialRemainderQty());
                }
                item.getQty().setActualBaseUnitQty(BigDecimal.ZERO);
                item.getQty().setActualPurchaseUnitQty(BigDecimal.ZERO);
            }
            return;
        }
        
        BigDecimal totalActualBaseQty;
        if (totalActualBaseUnitQty.compareTo(BigDecimal.ZERO) > 0) {
            totalActualBaseQty = totalActualBaseUnitQty;
        } else {
            totalActualBaseQty = totalActualPurchaseUnitQty.multiply(conversionRate);
        }
        
        var sortedItems = this.items.stream()
            .sorted((a, b) -> Long.compare(a.getInventoryId(), b.getInventoryId()))
            .toList();
        
        var totalReceiveQty = sortedItems.stream()
            .map(item -> item.getQty() != null && item.getQty().getReceiveQty() != null ? item.getQty().getReceiveQty() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (totalReceiveQty.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        
        var remainingActualBaseQty = totalActualBaseQty;
        for (int i = sortedItems.size() - 1; i >= 0; i--) {
            var item = sortedItems.get(i);
            if (item.getQty() == null) {
                item.setQty(new FactoryMaterialRemainderQty());
            }
            var itemReceiveQty = item.getQty().getReceiveQty() != null ? item.getQty().getReceiveQty() : BigDecimal.ZERO;
            var itemActualBaseQty = remainingActualBaseQty.compareTo(BigDecimal.ZERO) > 0 && itemReceiveQty.compareTo(BigDecimal.ZERO) > 0
                ? (itemReceiveQty.compareTo(remainingActualBaseQty) <= 0 ? itemReceiveQty : remainingActualBaseQty)
                : BigDecimal.ZERO;
            var itemActualPurchaseQty = itemActualBaseQty.compareTo(BigDecimal.ZERO) > 0 && conversionRate.compareTo(BigDecimal.ZERO) > 0
                ? itemActualBaseQty.divide(conversionRate, 8, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            item.getQty().setActualBaseUnitQty(itemActualBaseQty);
            item.getQty().setActualPurchaseUnitQty(itemActualPurchaseQty);
            remainingActualBaseQty = remainingActualBaseQty.subtract(itemActualBaseQty);
        }
    }

    public BigDecimal getActualBaseUnitQty() {
        return this.qty != null ? this.qty.getActualBaseUnitQty() : null;
    }

    public BigDecimal getActualPurchaseUnitQty() {
        return this.qty != null ? this.qty.getActualPurchaseUnitQty() : null;
    }

    public BigDecimal getConsumeQty() {
        return this.qty != null ? this.qty.getConsumeQty() : null;
    }

    public BigDecimal getRemainQty() {
        return this.qty != null ? this.qty.getRemainQty() : null;
    }
}
