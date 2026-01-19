package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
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

    @Column(name = "receive_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal receiveQty;

    public static FactoryMaterialRemainderItem create(FactoryMaterialRemainder remainder, Inventory inventory) {
        var item = new FactoryMaterialRemainderItem();
        item.factoryMaterialRemainder = remainder;
        item.inventoryId = inventory.getId();
        item.material = inventory.getUnit() != null ? inventory.getUnit().getMaterial() : null;
        item.receiveQty = inventory.getQuantity().getTotalQty();
        return item;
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
