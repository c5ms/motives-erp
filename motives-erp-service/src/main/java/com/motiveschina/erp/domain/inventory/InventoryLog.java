package com.motiveschina.erp.domain.inventory;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存记录
 */
@Getter
@Setter(AccessLevel.PROTECTED)
@Entity
@Table(name = "inventory_log")
public class InventoryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "inventory_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Inventory inventory;

    @Column(name = "way")
    @Enumerated(EnumType.ORDINAL)
    private InventoryLogWay way;

    @Column(name = "operation")
    @Enumerated(EnumType.ORDINAL)
    private InventoryLogOperation operation;

    // 操作时间
    @Column(name = "log_time")
    private LocalDateTime logTime;

    @Column(name = "change_qty")
    private BigDecimal changeQty;

    //todo 应该存操作人

    /**
     * 创建库存日志记录
     * @param inventory 库存实体
     * @param way 出库入库方式
     * @param operation 操作类型
     * @param changeQty 变化数量（增加为正数，扣除为负数）
     * @return 库存日志记录
     */
    public static InventoryLog create(Inventory inventory,InventoryLogWay way, InventoryLogOperation operation, BigDecimal changeQty) {
        var log = new InventoryLog();
        log.inventory = inventory;
        log.way = way;
        log.operation = operation;
        log.changeQty = changeQty;
        log.logTime = LocalDateTime.now();
        return log;
    }
}
