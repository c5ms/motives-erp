package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.common.style.Style;
import com.motiveschina.erp.domain.common.user.DingDept;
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
public class Inventory  {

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



    public static Inventory pending(InventoryUnit unit,
                                    InventoryLocation location,
                                    InventoryQty quantity) {
      var inventory = new Inventory();
      inventory.status = InventoryStatus.PENDING;
      inventory.unit = unit;
      inventory.location = location;
      inventory.quantity = quantity;
      inventory.totalValue = unit.totalPriceOf(quantity);
      inventory.empty = quantity.isEmpty();
      inventory.shared = false;
      inventory.locked = false;
      inventory.stockInTime = null;
      inventory.stockOutTime = null;
      return inventory;
    }

}
