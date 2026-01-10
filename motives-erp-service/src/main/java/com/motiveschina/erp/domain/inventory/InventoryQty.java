package com.motiveschina.erp.domain.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryQty {

    // 总数量, 表示真实存在的数量
    @Column(name = "total_qty", nullable = false)
    private BigDecimal totalQty = BigDecimal.ZERO;

    // 可用数量 等于 总数量 - 锁定数量
    @Column(name = "available_qty", nullable = false)
    private BigDecimal availableQty = BigDecimal.ZERO;

    // 在途数量，表示未来某个时间点可能会存在的数量
    @Column(name = "pending_qty", nullable = false)
    private BigDecimal pendingQty = BigDecimal.ZERO;

    // 锁定数量，锁定数量不能超过总数量，
    // 比如：如果业务人员申请一批库存调拨到其他订单生产计划上，则这部分库存被锁定，不能被其他订单使用，当对应的调拨单执行结束之后，这部分库存被出库
    @Column(name = "locked_qty", nullable = false)
    private BigDecimal lockedQty = BigDecimal.ZERO;

    public static InventoryQty pending(BigDecimal pendingQty) {
        var inventoryQty = new InventoryQty();
        inventoryQty.setPendingQty(pendingQty);
        inventoryQty.setAvailableQty(BigDecimal.ZERO);
        inventoryQty.setTotalQty(pendingQty);
        inventoryQty.setLockedQty(BigDecimal.ZERO);
        inventoryQty.setLockedQty(BigDecimal.ZERO);
        inventoryQty.setLockedQty(BigDecimal.ZERO);
        return inventoryQty;
    }

    public boolean isEmpty() {
        return BigDecimal.ZERO.equals(this.totalQty);
    }
}
