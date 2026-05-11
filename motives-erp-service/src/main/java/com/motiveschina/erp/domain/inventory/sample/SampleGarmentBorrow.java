package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_borrow")
public class SampleGarmentBorrow extends AbstractDomainRoot {

    @Column(name = "no")
    private String no;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private SampleGarmentBorrowStatus status;

    @Column(name = "borrower")
    private String borrower;

    @Column(name = "borrow_date")
    private LocalDate borrowDate;

    @Column(name = "borrow_object")
    @Enumerated(EnumType.STRING)
    private BorrowObjectType borrowObject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "return_due_date")
    private LocalDate returnDueDate;

    @Column(name = "received_time")
    private LocalDateTime receivedTime;

    @Column(name = "received_remark")
    private String receivedRemark;

    @Column(name = "lost_remark")
    private String lostRemark;

    @Column(name = "reason")
    private String reason;

    @OneToMany(mappedBy = SampleGarmentBorrowItem.Fields.borrow, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SampleGarmentBorrowItem> items = new ArrayList<>();

    public void addItem(SampleGarmentBorrowItem item) {
        items.add(item);
        item.setBorrow(this);
    }

    public void removeItem(SampleGarmentBorrowItem item) {
        items.remove(item);
        item.setBorrow(null);
    }

    @Transient
    public Integer getBorrowQty() {
        if (items == null || items.isEmpty()) return 0;
        return items.stream()
            .mapToInt(item -> item.getBorrowQty() != null ? item.getBorrowQty().intValue() : 0)
            .sum();
    }

    @Transient
    public Integer getReturnedQty() {
        if (items == null || items.isEmpty()) return 0;
        return items.stream()
            .mapToInt(item -> item.getReturnedQty() != null ? item.getReturnedQty().intValue() : 0)
            .sum();
    }

    @Transient
    public Integer getLostQty() {
        if (items == null || items.isEmpty()) return 0;
        return items.stream()
            .mapToInt(item -> item.getLostQty() != null ? item.getLostQty().intValue() : 0)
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