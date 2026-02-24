package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;


@Getter
@Setter
@Entity
@Table(name = "inventory_collate_order_item")
@FieldNameConstants
public class InventoryCollateOrderItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_collate_order_id")
    InventoryCollateOrder collateOrder;

    //库存ID
    @Column(name = "inventory_id")
    private Long inventoryId;

    //盘点后数量
    @Column(name = "quantity")
    private BigDecimal quantity;

}

