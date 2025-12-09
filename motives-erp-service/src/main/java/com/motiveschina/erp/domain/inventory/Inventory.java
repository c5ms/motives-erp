package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.shared.enums.InventoryStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 物料库存实体类
 */
@Getter
@Setter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "inventory")
public class Inventory implements ToSku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 库存状态： 正常在库，待入库，投产中
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryStatus status;

    // 什么东西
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

    // 责任部门
    @Column(name = "department_id")
    private Long departmentId;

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

    // 库存锁, 表示当前库存被占用情况
    @OneToMany(mappedBy = "inventory")
    private List<InventoryLock> locks = new ArrayList<>();

    @Builder
    public Inventory(InventoryUnit unit,
                     InventoryLocation location,
                     InventoryQty quantity,
                     Long departmentId,
                     InventoryStatus status) {
        this.unit = unit;
        this.location = location;
        this.quantity = quantity;
        this.totalValue = unit.totalPriceOf(quantity);
        this.departmentId = departmentId;
        this.empty = quantity.isEmpty();
        this.shared = false;
        this.locked = false;
        this.stockInTime = null;
        this.stockOutTime = null;
        this.status = status;
        this.locks = new ArrayList<>();
    }


    public static Inventory pending(InventoryUnit unit,
                                    InventoryLocation location,
                                    InventoryQty quantity,
                                    Long departmentId) {
        return Inventory.builder()
            .unit(unit)
            .location(location)
            .quantity(quantity)
            .departmentId(departmentId)
            .status(InventoryStatus.PENDING)
            .build();
    }

    @Override
    public String toSku() {
        return String.format("%s@%s", unit.toSku(), location.toSku());
    }
}
