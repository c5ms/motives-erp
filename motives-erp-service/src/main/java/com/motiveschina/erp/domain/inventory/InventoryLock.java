package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.shared.no.No;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存锁，表示当前库存被占用情况，通常出库的时候会先申请库存锁，然后依据库存锁来出库。
 */
@Getter
@Setter(AccessLevel.PROTECTED)
@Entity
@Table(name = "inventory_lock")
public class InventoryLock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 业务单据
    @Embedded
    private No bizNo;

    // 库存
    @JoinColumn(name = "inventory_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Inventory inventory;

    // 数量
    @Column(name = "qty")
    private BigDecimal qty;

    // 时间
    @Column(name = "lock_time")
    private LocalDateTime lockTime;


}
