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
import java.math.RoundingMode;

@Entity
@Table(name = "factory_material_remainder_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialRemainderItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_material_remain_id", nullable = false)
    private FactoryMaterialRemain factoryMaterialRemain;

    @Column(name = "inventory_id", nullable = false)
    private Long inventoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Embedded
    private FactoryMaterialRemainderQty qty;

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

    public static FactoryMaterialRemainderItem create(FactoryMaterialRemain remain, Inventory inventory) {
        var item = new FactoryMaterialRemainderItem();
        item.factoryMaterialRemain = remain;
        item.inventoryId = inventory.getId();
        item.material = inventory.getUnit() != null ? inventory.getUnit().getMaterial() : null;
        item.qty = new FactoryMaterialRemainderQty();
        item.qty.setReceiveQty(inventory.getQuantity().getTotalQty());
        return item;
    }

    public void updateReceiveQty(BigDecimal receiveQty) {
        if (this.qty == null) {
            this.qty = new FactoryMaterialRemainderQty();
        }
        this.qty.setReceiveQty(receiveQty != null ? receiveQty : BigDecimal.ZERO);
    }

    public void updateConsumeQty(BigDecimal consumeQty) {
        if (this.qty == null) {
            this.qty = new FactoryMaterialRemainderQty();
            this.qty.setReceiveQty(BigDecimal.ZERO);
        }
        var receiveQty = this.qty.getReceiveQty() != null ? this.qty.getReceiveQty() : BigDecimal.ZERO;
        var c = consumeQty != null ? consumeQty : BigDecimal.ZERO;
        this.qty.setConsumeQty(c);
        this.qty.setRemainQty(receiveQty.subtract(c));
    }

    public void updateActualBaseUnitQty(BigDecimal actualBaseUnitQty, BigDecimal conversionRate) {
        if (this.qty == null) {
            this.qty = new FactoryMaterialRemainderQty();
            this.qty.setReceiveQty(BigDecimal.ZERO);
        }
        var base = actualBaseUnitQty != null ? actualBaseUnitQty : BigDecimal.ZERO;
        var rate = conversionRate != null && conversionRate.compareTo(BigDecimal.ZERO) > 0 ? conversionRate : BigDecimal.ONE;
        this.qty.setActualBaseUnitQty(base);
        this.qty.setActualPurchaseUnitQty(base.divide(rate, 8, RoundingMode.HALF_UP));
    }

    public void updateDescriptions(String businessDescription, String factoryDescription) {
        this.businessDescription = businessDescription;
        this.factoryDescription = factoryDescription;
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
