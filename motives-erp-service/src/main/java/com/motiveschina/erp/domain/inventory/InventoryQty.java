package com.motiveschina.erp.domain.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryQty {

    // 总数量, 表示真实存在的数量
    @Column(name = "total_qty")
    private BigDecimal totalQty = BigDecimal.ZERO;

    // 可用数量 等于 总数量 - 锁定数量
    @Column(name = "available_qty")
    private BigDecimal availableQty = BigDecimal.ZERO;

    // 锁定数量，锁定数量不能超过总数量，
    @Column(name = "locked_qty")
    private BigDecimal lockedQty = BigDecimal.ZERO;

    public static InventoryQty qty(BigDecimal qty) {
        var inventoryQty = new InventoryQty();
        inventoryQty.setTotalQty(qty);
        inventoryQty.setAvailableQty(qty);
        inventoryQty.setLockedQty(BigDecimal.ZERO);
        return inventoryQty;
    }

    public static InventoryQty resetQty() {
        var inventoryQty = new InventoryQty();
        inventoryQty.setTotalQty(BigDecimal.ZERO);
        inventoryQty.setAvailableQty(BigDecimal.ZERO);
        inventoryQty.setLockedQty(BigDecimal.ZERO);
        return inventoryQty;
    }

    public boolean isEmpty() {
        return BigDecimal.ZERO.compareTo(this.totalQty) == 0;
    }

}
