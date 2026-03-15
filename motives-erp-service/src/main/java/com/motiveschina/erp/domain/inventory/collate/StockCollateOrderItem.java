package com.motiveschina.erp.domain.inventory.collate;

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
public class StockCollateOrderItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_collate_order_id")
    StockCollateOrder collateOrder;

    @Column(name = "stock_id")
    private Long stockId;

    @Column(name = "quantity")
    private BigDecimal quantity;

}
