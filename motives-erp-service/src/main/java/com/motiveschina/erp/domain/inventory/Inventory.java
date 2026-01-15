package com.motiveschina.erp.domain.inventory;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryStatus status;

    // 怎么来的
    @Column(name = "sorce")
    private InventorySource source;

    // 为了干什么
    @Column(name = "type")
    private InventoryType type;

    // 库存的东西是什么
    @Embedded
    private InventoryUnit sku;

    // 业务上下文
    @Embedded
    private InventoryCtx ctx;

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

    public static Inventory create(InventoryUnit sku,
                                   InventoryLocation location,
                                   InventoryQty quantity) {
        var inventory = new Inventory();
        inventory.sku = sku;
        inventory.location = location;
        inventory.quantity = quantity;
        inventory.totalValue = sku.totalPriceOf(quantity);
        inventory.empty = quantity.isEmpty();
        inventory.shared = false;
        inventory.locked = false;
        inventory.stockInTime = LocalDateTime.now();
        inventory.stockOutTime = null;
        inventory.status = InventoryStatus.NORMAL;
        return inventory;
    }

}
