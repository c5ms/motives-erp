package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Getter
@Setter
@Entity
@Table(name = "inventory_transfer_order")
@FieldNameConstants
public class InventoryTransferOrder extends AbstractDomainRoot {

    /**
     * 调拨单编号
     */
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    /**
     * 业务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "biz_type", length = 30)
    private InventoryTransferOrderBizType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    /**
     * 所在位置
     */
    @Embedded
    //todo这个字段可能从仓库调拨出来
    private InventorySourceLocation sourceLocation;

    /**
     * 调入到的位置
     */
    @Embedded
    private InventoryTargetLocation targetLocation;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private InventoryTransferOrderStatus status = InventoryTransferOrderStatus.DRAFT;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    @OneToMany(mappedBy = "transfer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InventoryTransferOrderItem> item = new ArrayList<>();

    /**
     * 创建库存调拨单
     */
    public static InventoryTransferOrder create(OrderNo no) {
        var transfer = new InventoryTransferOrder();
        transfer.no = no;
        transfer.status = InventoryTransferOrderStatus.DRAFT;
        return transfer;
    }

    /**
     * 提交调拨单
     */
    public void submit() {
        AssertionUtils.must(this.status == InventoryTransferOrderStatus.DRAFT, "调拨单状态无效");
        this.status = InventoryTransferOrderStatus.ONGOING;
    }


    public void checkEditable() {
        AssertionUtils.must(this.status == InventoryTransferOrderStatus.DRAFT || this.status == InventoryTransferOrderStatus.REFUSE, "只有草稿或审核拒绝状态的调拨单才能编辑明细");
    }

    /**
     * 查找明细项
     */
    public Optional<InventoryTransferOrderItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.item.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    /**
     * 创建新的明细项
     */
    public InventoryTransferOrderItem createNewItem() {
        var item = new InventoryTransferOrderItem();
        item.setTransfer(this);
        this.item.add(item);
        return item;
    }

    /**
     * 移除指定的明细项
     */
    public List<InventoryTransferOrderItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream()
            .map(this::findItem)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        this.item.removeAll(removed);
        return removed;
    }

}
