package com.motiveschina.erp.domain.inventory.stock;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 库存数量 - 记录总数、可用数、锁定数
 */
@Getter
@Setter(AccessLevel.PUBLIC)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class StockQty {

    // 总数量：实际存在的数量
    @Column(name = "total_qty")
    private BigDecimal totalQty = BigDecimal.ZERO;

    // 可用数量 = 总数量 - 锁定数量
    @Column(name = "available_qty")
    private BigDecimal availableQty = BigDecimal.ZERO;

    // 锁定数量：被预留或冻结的数量
    @Column(name = "locked_qty")
    private BigDecimal lockedQty = BigDecimal.ZERO;

    /**
     * 创建库存数量
     */
    public static StockQty of(BigDecimal totalQty) {
        StockQty stockQty = new StockQty();
        stockQty.setTotalQty(totalQty != null ? totalQty : BigDecimal.ZERO);
        stockQty.setAvailableQty(totalQty != null ? totalQty : BigDecimal.ZERO);
        stockQty.setLockedQty(BigDecimal.ZERO);
        return stockQty;
    }

    /**
     * 创建零数量
     */
    public static StockQty zero() {
        return new StockQty();
    }

    /**
     * 是否为空（总数量为 0）
     */
    public boolean isEmpty() {
        return BigDecimal.ZERO.compareTo(this.totalQty) == 0;
    }

    /**
     * 是否有可用数量
     */
    public boolean hasAvailable() {
        return this.availableQty != null && this.availableQty.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 是否有锁定数量
     */
    public boolean hasLocked() {
        return this.lockedQty != null && this.lockedQty.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 清零所有数量
     */
    public void reset() {
        this.totalQty = BigDecimal.ZERO;
        this.availableQty = BigDecimal.ZERO;
        this.lockedQty = BigDecimal.ZERO;
    }

    /**
     * 计算总价值
     */
    public BigDecimal calculateTotalValue(BigDecimal unitPrice) {
        if (unitPrice == null || this.totalQty == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(this.totalQty);
    }
}
