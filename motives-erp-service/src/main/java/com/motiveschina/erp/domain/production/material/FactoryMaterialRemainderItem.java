package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "factory_material_remainder_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialRemainderItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_material_remainder_id", nullable = false)
    private FactoryMaterialRemainder factoryMaterialRemainder;

    @Column(name = "inventory_id", nullable = false)
    private Long inventoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Embedded
    private FactoryMaterialRemainderQty qty;
    public static FactoryMaterialRemainderItem create(FactoryMaterialRemainder remainder, Inventory inventory) {
        var item = new FactoryMaterialRemainderItem();
        item.factoryMaterialRemainder = remainder;
        item.inventoryId = inventory.getId();
        item.material = inventory.getUnit() != null ? inventory.getUnit().getMaterial() : null;
        item.qty = new FactoryMaterialRemainderQty();
        item.qty.setReceiveQty(inventory.getQuantity().getTotalQty());
        return item;
    }

    public GroupKey buildGroupKey() {
        return new GroupKey(material.getId());
    }

    public BigDecimal getReceiveQty() {
        return this.qty != null ? this.qty.getReceiveQty() : null;
    }

    public BigDecimal getConsumeQty() {
        return this.qty != null ? this.qty.getConsumeQty() : null;
    }

    public BigDecimal getRemainQty() {
        return this.qty != null ? this.qty.getRemainQty() : null;
    }

    public BigDecimal getActualBaseUnitQty() {
        return this.qty != null ? this.qty.getActualBaseUnitQty() : null;
    }

    public BigDecimal getActualPurchaseUnitQty() {
        return this.qty != null ? this.qty.getActualPurchaseUnitQty() : null;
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
