package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 样衣借样明细
 */
@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_borrow_line")
public class SampleGarmentBorrowLine extends AbstractDomainRoot {

    // ==================== 身份域 ====================

    /**
     * 借样单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private SampleGarmentBorrowOrder order;

    /**
     * 库存
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id")
    private Stock stock;

    // ==================== 计划域 ====================

    /**
     * 借出数量
     */
    @Column(name = "borrow_qty")
    private Integer borrowQty;

    // ==================== 执行域 ====================

    /**
     * 已归还数量
     */
    @Column(name = "returned_qty")
    private Integer returnedQty;

    /**
     * 已丢失数量
     */
    @Column(name = "lost_qty")
    private Integer lostQty;

    // ==================== 计算属性 ====================

    @Transient
    public Integer getUnreturnedQty() {
        int borrow = borrowQty != null ? borrowQty : 0;
        int returned = returnedQty != null ? returnedQty : 0;
        int lost = lostQty != null ? lostQty : 0;
        return borrow - returned - lost;
    }
}
