package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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

    public static final ErrorCode CANNOT_CANCEL_NOT_EMPTY = SimpleErrorCode.of("CANNOT_CANCEL_NOT_EMPTY", "当前库存已被使用,无法退回");
    public static final ErrorCode CANNOT_CANCEL_LOCKED = SimpleErrorCode.of("CANNOT_CANCEL_LOCKED", "存在锁定数量的库存不能退回");
    public static final ErrorCode INSUFFICIENT_AVAILABLE_QTY = SimpleErrorCode.of("INSUFFICIENT_AVAILABLE_QTY", "可用数量不足");
    public static final ErrorCode INVALID_CONSUME_QTY = SimpleErrorCode.of("INVALID_CONSUME_QTY", "操作数量必须大于0");
    public static final ErrorCode INVENTORY_LOCKED =  SimpleErrorCode.of("INVENTORY_LOCKED", "库存已被锁定，无法操作");
    public static final ErrorCode CANNOT_FORWARD_HAS_LOCKED_QTY = SimpleErrorCode.of("CANNOT_FORWARD_HAS_LOCKED_QTY", "存在锁定数量的库存不能结转");
    public static final ErrorCode CANNOT_FORWARD_INVALID_STATUS = SimpleErrorCode.of("CANNOT_FORWARD_INVALID_STATUS", "只有正常状态的库存才能结转");
    public static final ErrorCode CANNOT_FORWARD_NO_AVAILABLE_QTY = SimpleErrorCode.of("CANNOT_FORWARD_NO_AVAILABLE_QTY", "可用数量必须大于0才能结转");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryStatus status;

    // 怎么来的
    @Embedded
    private InventoryCtx ctx;

    // 库存的东西是什么
    @Embedded
    private InventoryUnit unit;

    // 在什么位置
    @Embedded
    private InventoryLocation location;

    // 有多少
    @Embedded
    private InventoryQty quantity;

    // 总价值
    @Column(name = "total_value", nullable = false)
    private BigDecimal totalValue;

    // 是否为空
    @Column(name = "is_empty", nullable = false)
    private boolean empty = false;

    // 是否共享：所有部门可用，通常在进入金州仓库一个月之后，系统自动置为共享
    @Column(name = "is_shared", nullable = false)
    private boolean shared = false;

    // 是否锁定：处于某种原因，比如盘库，整个库存被锁定，“locked=true时，禁止所有库存变动
    @Column(name = "is_locked", nullable = false)
    private boolean locked = false;

    // (最后)入库时间
    @Column(name = "stock_in_time")
    private LocalDateTime stockInTime;

    // (最后)出库时间
    @Column(name = "stock_out_time")
    private LocalDateTime stockOutTime;

    public static Inventory create(InventoryCtx ctx ,InventoryUnit unit,
                                   InventoryLocation location,
                                   InventoryQty quantity) {
        var inventory = new Inventory();
        inventory.ctx = ctx;
        inventory.unit = unit;
        inventory.location = location;
        inventory.quantity = quantity;
        inventory.totalValue = unit.totalPriceOf(quantity);
        inventory.empty = quantity.isEmpty();
        inventory.shared = false;
        inventory.locked = false;
        inventory.stockInTime = LocalDateTime.now();
        inventory.stockOutTime = null;
        inventory.status = InventoryStatus.NORMAL;
        return inventory;
    }

    public void validateCanCancel() {
        AssertionUtils.must(!this.empty, CANNOT_CANCEL_NOT_EMPTY);
        AssertionUtils.must(!this.locked, INVENTORY_LOCKED);
        AssertionUtils.must(this.quantity.getLockedQty().compareTo(BigDecimal.ZERO) <= 0, CANNOT_CANCEL_LOCKED);
    }


    public void completeInventory() {
        AssertionUtils.must(this.quantity.getLockedQty().compareTo(BigDecimal.ZERO) <= 0, CANNOT_FORWARD_HAS_LOCKED_QTY);
        AssertionUtils.must(this.status == InventoryStatus.NORMAL, CANNOT_FORWARD_INVALID_STATUS);
        AssertionUtils.must(this.quantity.getAvailableQty().compareTo(BigDecimal.ZERO) > 0, CANNOT_FORWARD_NO_AVAILABLE_QTY);
        this.quantity = InventoryQty.resetQty();
        this.status = InventoryStatus.EMPTY;
        this.totalValue = this.unit.totalPriceOf(this.quantity);
        this.empty = quantity.getTotalQty().compareTo(BigDecimal.ZERO) <= 0;
        this.stockOutTime = LocalDateTime.now();

    }

    public Inventory forwardInventory(BigDecimal availableQty) {
        //上游来源关联单据
        InventoryCtx ctx = InventoryCtx.forward(this.ctx);
        //确认是什么东西
        var unit = this.unit;
        //确认在什么位置
        var location = this.location;
        //确认数量多少
        var qty = InventoryQty.qty(availableQty);

        return Inventory.create(ctx, unit, location, qty);

    }

    /**
     * 确认库存使用(无锁定库存版)
     */
    public void confirmQty(BigDecimal receiveQty) {
        AssertionUtils.must(!this.locked, INVENTORY_LOCKED);
        AssertionUtils.must(this.quantity.getAvailableQty().compareTo(receiveQty) >= 0, INSUFFICIENT_AVAILABLE_QTY);

        var availableQty = this.quantity.getAvailableQty();
        var newAvailableQty = availableQty.subtract(receiveQty);

        this.quantity.setAvailableQty(newAvailableQty);
        this.quantity.setTotalQty(newAvailableQty);
        this.totalValue = this.unit.totalPriceOf(this.quantity);
        this.empty = quantity.isEmpty();
        if (this.empty) {
            this.status = InventoryStatus.EMPTY;
        }
    }

    /**
     * 锁定库存
     */
    public void lockAvailableQty(BigDecimal receiveQty) {
        AssertionUtils.must(receiveQty != null && receiveQty.compareTo(BigDecimal.ZERO) > 0, INVALID_CONSUME_QTY);
        AssertionUtils.must(!this.locked, INVENTORY_LOCKED);
        AssertionUtils.must(this.quantity.getAvailableQty().compareTo(receiveQty) >= 0, INSUFFICIENT_AVAILABLE_QTY);

        var availableQty = this.quantity.getAvailableQty();
        var lockedQty = this.quantity.getLockedQty();
        var newAvailableQty = availableQty.subtract(receiveQty);
        var newLockedQty = lockedQty.add(receiveQty);

        this.quantity.setAvailableQty(newAvailableQty);
        this.quantity.setLockedQty(newLockedQty);
        this.quantity.setTotalQty(this.quantity.getAvailableQty().add(this.quantity.getLockedQty()));
        this.locked = true;
    }

    /**
     * 调拨退回数量(无锁定库存版本)
     */
    public void cancelQtyForTransfer(BigDecimal transferQty) {
        AssertionUtils.must(!this.locked, INVENTORY_LOCKED);
        AssertionUtils.must(transferQty != null && transferQty.compareTo(BigDecimal.ZERO) > 0, INVALID_CONSUME_QTY);
        var availableQty = this.quantity.getAvailableQty();
        var newAvailableQty = availableQty.add(transferQty);
        this.quantity.setAvailableQty(newAvailableQty);
        this.quantity.setTotalQty(newAvailableQty);
        this.totalValue = this.unit.totalPriceOf(this.quantity);
        this.empty = quantity.isEmpty();
        this.status = InventoryStatus.NORMAL;
    }

    /**
     * 库存回退(无锁定库存版)
     */
    public void cancelQty(BigDecimal receiveQty) {
        AssertionUtils.must(this.status != InventoryStatus.EMPTY, "只有出清的库存单可以退回");
        AssertionUtils.must(receiveQty != null && receiveQty.compareTo(BigDecimal.ZERO) > 0, INVALID_CONSUME_QTY);
        var availableQty = this.quantity.getAvailableQty();
        var newAvailableQty = availableQty.add(receiveQty);

        this.quantity.setAvailableQty(newAvailableQty);
        this.quantity.setTotalQty(newAvailableQty);
        this.totalValue = this.unit.totalPriceOf(this.quantity);
        this.status = InventoryStatus.NORMAL;
        this.empty = quantity.isEmpty();
    }

    /**
     * 确认库存使用(锁定库存版)
     */
    public void unlockConfirmQty() {
        AssertionUtils.must(this.locked, "当前库存未发起核料,不能进行确认");
        AssertionUtils.must(this.quantity.getLockedQty().compareTo(BigDecimal.ZERO) <= 0, "未存在库存锁定核料数量,不能进行确认");
        var availableQty = this.quantity.getAvailableQty();
        var newLockedQty = BigDecimal.ZERO;
        var newAvailableQty = availableQty.add(newLockedQty);

        this.quantity.setLockedQty(newLockedQty);
        this.quantity.setAvailableQty(newAvailableQty);
        this.quantity.setTotalQty(newAvailableQty.add(newLockedQty));
        this.totalValue = this.unit.totalPriceOf(this.quantity);
        this.empty = quantity.isEmpty();
        if (newLockedQty.compareTo(BigDecimal.ZERO) <= 0) {
            this.locked = false;
        }
        if (this.empty) {
            this.status = InventoryStatus.EMPTY;
        }
    }

    /**
     * 库存回退(锁定库存版)
     */
    public void unlockCancelQty() {
        AssertionUtils.must(this.locked, "当前库存未发起核料,不能进行退回");
        var lockedQty = this.quantity.getLockedQty();
        AssertionUtils.must(lockedQty.compareTo(BigDecimal.ZERO) > 0, "未存在库存锁定核料数量,不能进行退回");

        var availableQty = this.quantity.getAvailableQty();
        var newLockedQty = BigDecimal.ZERO;
        var newAvailableQty = availableQty.add(lockedQty);

        this.quantity.setLockedQty(newLockedQty);
        this.quantity.setAvailableQty(newAvailableQty);
        this.quantity.setTotalQty(newAvailableQty.add(newLockedQty));
        this.totalValue = this.unit.totalPriceOf(this.quantity);
        this.locked = false;
        this.empty = quantity.isEmpty();
        if (this.empty) {
            this.status = InventoryStatus.EMPTY;
        }
    }

}
