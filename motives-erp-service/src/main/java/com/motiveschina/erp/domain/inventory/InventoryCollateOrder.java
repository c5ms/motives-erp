package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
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
@Table(name = "inventory_collate_order")
@Getter
@Setter
@FieldNameConstants
public class InventoryCollateOrder extends AbstractDomainRoot {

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
    private InventoryCollateOrderStatus status;

    @Column(name = "remark")
    private String remark;

    @OneToMany(mappedBy = "collateOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InventoryCollateOrderItem> items = new ArrayList<>();

    public static InventoryCollateOrder create(OrderNo no, LocalDate planStartDate, LocalDate planEndDate) {
        var order = new InventoryCollateOrder();
        order.no = no;
        order.planStartDate = planStartDate;
        order.planEndDate = planEndDate;
        order.status = InventoryCollateOrderStatus.DRAFT;
        return order;
    }

    public void submit() {
        AssertionUtils.must(this.status == InventoryCollateOrderStatus.DRAFT, "只有草稿状态才能提交");
        this.status = InventoryCollateOrderStatus.ONGOING;
    }


    public Optional<InventoryCollateOrderItem> findItem(Long itemId) {
        if (itemId == null || items == null) return Optional.empty();
        return items.stream().filter(item -> Objects.equals(item.getId(), itemId)).findFirst();
    }

    public InventoryCollateOrderItem addItem(Long inventoryId) {
        var item = new InventoryCollateOrderItem();
        item.setCollateOrder(this);
        item.setInventoryId(inventoryId);
        if (items == null) items = new ArrayList<>();
        items.add(item);
        return item;
    }

    public void removeItems(List<Long> itemIds) {
        if (items == null || itemIds == null) return;
        items.removeIf(item -> itemIds.contains(item.getId()));
    }
}
