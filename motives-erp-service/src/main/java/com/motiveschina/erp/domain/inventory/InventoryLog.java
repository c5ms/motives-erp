package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.shared.enums.InventoryOperation;
import com.motiveschina.erp.domain.shared.values.OrderNo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存记录
 */
@Getter
@Setter
@Entity
@Table(name = "inventory_log")
public class InventoryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "inventory_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Inventory inventory;

    // 入库类型，入库、出库
    @Column(name = "operation")
    @Enumerated(EnumType.ORDINAL)
    private InventoryOperation operation;

    // 业务单据
    @Embedded
    private OrderNo bizOrderNo;

    // 业务时间
    @Column(name = "oper_time")
    private LocalDateTime operTime;

    // 操作时间
    @Column(name = "log_time")
    private LocalDateTime logTime;

    @Column(name = "from_qty")
    private BigDecimal fromQty;

    @Column(name = "change_qty")
    private BigDecimal changeQty;

    @Column(name = "final_qty")
    private BigDecimal finalQty;

}
