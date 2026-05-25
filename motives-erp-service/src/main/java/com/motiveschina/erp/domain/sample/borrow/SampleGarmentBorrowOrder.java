package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 样衣借样单（主实体）
 */
@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_borrow_order")
public class SampleGarmentBorrowOrder extends AbstractDomainRoot {

    // ==================== 身份域 ====================

    /**
     * 单据编号
     */
    @Column(name = "no")
    private OrderNo no;

    /**
     * 借样对象类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "borrow_target")
    private SampleGarmentBorrowTarget borrowTarget;

    /**
     * 仓库
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    /**
     * 客户（三选一）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 工厂（三选一）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 供应商（三选一）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // ==================== 需求域 ====================

    /**
     * 借样人
     */
    @Column(name = "borrower")
    private String borrower;

    /**
     * 借样日期
     */
    @Column(name = "borrow_date")
    private LocalDate borrowDate;

    /**
     * 借样原因
     */
    @Column(name = "reason")
    private String reason;

    // ==================== 计划域 ====================

    /**
     * 归还期限
     */
    @Column(name = "return_due_date")
    private LocalDate returnDueDate;

    // ==================== 结果域 ====================

    /**
     * 单据状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SampleGarmentBorrowStatus status;

    // ==================== 明细 ====================

    @OneToMany(mappedBy = SampleGarmentBorrowLine.Fields.order, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SampleGarmentBorrowLine> lines = new ArrayList<>();

    public void addLine(SampleGarmentBorrowLine line) {
        lines.add(line);
        line.setOrder(this);
    }

    public void removeLine(SampleGarmentBorrowLine line) {
        lines.remove(line);
        line.setOrder(null);
    }

    // ==================== 状态方法 ====================

    /**
     * 审批通过，单据生效
     */
    public void approve() {
        AssertionUtils.must(status == SampleGarmentBorrowStatus.DRAFT, "只有草稿状态可审批");
        AssertionUtils.must(CollectionUtils.isNotEmpty(lines), "借样单必须有明细");
        for (SampleGarmentBorrowLine line : lines) {
            AssertionUtils.must(line.getBorrowQty() != null && line.getBorrowQty() > 0, "借出数量必须大于0");
        }
        this.status = SampleGarmentBorrowStatus.EFFECTIVE;
    }

    /**
     * 办结小库存（归还+丢失 >= 借出量）
     */
    public void complete() {
        AssertionUtils.must(status == SampleGarmentBorrowStatus.EFFECTIVE, "只有已生效单据可办结");
        AssertionUtils.must(isFinished(), "归还量+丢失量还未达到借出量，不可办结");
        this.status = SampleGarmentBorrowStatus.COMPLETED;
    }

    // ==================== 计算属性 ====================

    @Transient
    public Integer getBorrowQty() {
        if (lines == null || lines.isEmpty()) return 0;
        return lines.stream()
            .mapToInt(line -> line.getBorrowQty() != null ? line.getBorrowQty() : 0)
            .sum();
    }

    @Transient
    public Integer getReturnedQty() {
        if (lines == null || lines.isEmpty()) return 0;
        return lines.stream()
            .mapToInt(line -> line.getReturnedQty() != null ? line.getReturnedQty() : 0)
            .sum();
    }

    @Transient
    public Integer getLostQty() {
        if (lines == null || lines.isEmpty()) return 0;
        return lines.stream()
            .mapToInt(line -> line.getLostQty() != null ? line.getLostQty() : 0)
            .sum();
    }

    @Transient
    public Integer getUnreturnedQty() {
        return getBorrowQty() - getReturnedQty() - getLostQty();
    }

    @Transient
    public boolean isFinished() {
        return getReturnedQty() + getLostQty() >= getBorrowQty();
    }
}
