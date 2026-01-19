package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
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

    @Column(name = "receive_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal receiveQty = BigDecimal.ZERO;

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
        this.receiveQty = this.items.stream()
            .map(FactoryMaterialRemainderItem::getReceiveQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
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
}
