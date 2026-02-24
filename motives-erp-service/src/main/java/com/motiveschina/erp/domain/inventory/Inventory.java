package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.annotation.Nonnull;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物料库存实体类
 */
@Getter
@Setter(AccessLevel.PROTECTED)
@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private InventoryStatus status;

    // 怎么来的
    @Embedded
    @Nonnull
    private InventoryCtx ctx;

    // 库存的东西是什么
    @Embedded
    @Nonnull
    private InventoryUnit unit;

    // 在什么位置
    @Embedded
    @Nonnull
    private InventoryLocation location;

    // 有多少
    @Embedded
    @Nonnull
    private InventoryQty quantity;

    // 总价值
    @Column(name = "total_value")
    private BigDecimal totalValue;

    // 是否为空
    @Column(name = "is_empty")
    private boolean empty = false;

    // 是否共享：所有部门可用，通常在进入金州仓库一个月之后，系统自动置为共享
    @Column(name = "is_shared")
    private boolean shared = false;

    // 是否锁定：处于某种原因，比如盘库，整个库存被锁定，“locked=true时，禁止所有库存变动
    @Column(name = "is_locked")
    private boolean locked = false;

    // (最后)入库时间
    @Column(name = "stock_in_time")
    private LocalDateTime stockInTime;

    // (最后)出库时间
    @Column(name = "stock_out_time")
    private LocalDateTime stockOutTime;

    public static Inventory create(InventoryCtx ctx, InventoryUnit unit, InventoryLocation location) {
        return create(ctx, unit, location, null);
    }

    public static Inventory create(InventoryCtx ctx, InventoryUnit unit, InventoryLocation location, java.time.LocalDateTime stockInTime) {
        var inventory = new Inventory();
        inventory.ctx = ctx;
        inventory.unit = unit;
        inventory.location = location;
        inventory.shared = false;
        inventory.locked = false;
        inventory.stockInTime = stockInTime != null ? stockInTime : LocalDateTime.now();
        inventory.stockOutTime = null;
        inventory.status = InventoryStatus.NORMAL;
        return inventory;
    }

    public void validateCanCancel() {
        AssertionUtils.must(!this.empty, "当前库存已被使用，无法退回");
        AssertionUtils.must(!this.locked, "库存已被锁定，无法操作");
        AssertionUtils.must(this.quantity.getLockedQty().compareTo(BigDecimal.ZERO) <= 0, "存在锁定数量的库存不能退回");
    }


    public void completeInventory() {
        AssertionUtils.must(this.quantity.getLockedQty().compareTo(BigDecimal.ZERO) <= 0, "存在锁定数量的库存不能结转");
        AssertionUtils.must(this.status == InventoryStatus.NORMAL, "只有正常状态的库存才能结转");
        AssertionUtils.must(this.quantity.getAvailableQty().compareTo(BigDecimal.ZERO) > 0, "可用数量必须大于0才能结转");
        this.quantity = InventoryQty.resetQty();
        this.status = InventoryStatus.EMPTY;
        this.totalValue = this.unit.totalPriceOf(this.quantity);
        this.empty = quantity.getTotalQty().compareTo(BigDecimal.ZERO) <= 0;
        this.stockOutTime = LocalDateTime.now();

    }

    public Inventory forwardInventory() {
        //上游来源关联单据
        InventoryCtx ctx = InventoryCtx.forward(this.ctx);
        //确认是什么东西
        var unit = this.unit;
        //确认在什么位置
        var location = this.location;
        return Inventory.create(ctx, unit, location);

    }

    public void updateQuantity(BigDecimal totalQty) {
        this.quantity = InventoryQty.qty(totalQty != null ? totalQty : BigDecimal.ZERO);
        this.totalValue = this.unit.totalPriceOf(this.quantity);
        this.empty = quantity.isEmpty();
        if (this.empty) {
            this.status = InventoryStatus.EMPTY;
        } else {
            this.status = InventoryStatus.NORMAL;
        }
    }

    public void updateStockOutTime(java.time.LocalDateTime time) {
        this.stockOutTime = time;
    }

    public void lock() {
        this.locked = true;
    }

    public void unlock() {
        this.locked = false;
    }

    public void applyLocked(boolean locked) {
        if (locked) {
            lock();
        } else {
            unlock();
        }
    }

    public void markShared(boolean shared) {
        this.shared = shared;
    }

    public void applyShared(boolean shared) {
        markShared(shared);
    }
}
