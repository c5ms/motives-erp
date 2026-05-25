package com.motiveschina.erp.domain.inventory.collate;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "stock_collate_order")
@Getter
@Setter
@FieldNameConstants
public class StockCollateOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Column(name = "plan_start_date", nullable = false)
    private LocalDate planStartDate;

    @Column(name = "plan_end_date", nullable = false)
    private LocalDate planEndDate;

    @Column(name = "actual_end_date")
    private LocalDate actualEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private StockCollateOrderStatus status;

    @Column(name = "remark")
    private String remark;

    @OneToMany(mappedBy = "collateOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StockCollateOrderItem> items = new ArrayList<>();

    public static StockCollateOrder create(OrderNo no, LocalDate planStartDate, LocalDate planEndDate) {
        StockCollateOrder collateOrder = new StockCollateOrder();
        collateOrder.no = no;
        collateOrder.planStartDate = planStartDate;
        collateOrder.planEndDate = planEndDate;
        collateOrder.status = StockCollateOrderStatus.DRAFT;
        return collateOrder;
    }

    public void submit() {
        AssertionUtils.must(this.status == StockCollateOrderStatus.DRAFT, "只有草稿状态才能提交");
        this.status = StockCollateOrderStatus.ONGOING;
    }


    public Optional<StockCollateOrderItem> findItem(Long itemId) {
        if (itemId == null || items == null) return Optional.empty();
        return items.stream().filter(item -> Objects.equals(item.getId(), itemId)).findFirst();
    }

    /**
     * 按 Stock 新增明细
     */
    public StockCollateOrderItem addItem(Long stockId) {
        StockCollateOrderItem orderItem = new StockCollateOrderItem();
        orderItem.setCollateOrder(this);
        orderItem.setStockId(stockId);
        if (items == null) items = new ArrayList<>();
        items.add(orderItem);
        return orderItem;
    }

    public void removeItems(List<Long> itemIds) {
        if (items == null || itemIds == null) return;
        items.removeIf(item -> itemIds.contains(item.getId()));
    }
}
