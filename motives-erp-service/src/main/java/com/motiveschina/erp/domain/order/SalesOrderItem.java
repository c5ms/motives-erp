package com.motiveschina.erp.domain.order;

import com.google.common.collect.Lists;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Table(name = "sales_order_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderItem extends AbstractDomainRoot {

    /**
     * 主订单ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id", nullable = false,referencedColumnName = "id")
    private SalesOrder salesOrder;

    /**
     * 客户单号
     */
    @Column(nullable = false, length = 50)
    private String customerOrderNo;

    /**
     * 客户子单号
     */
    @Column(name = "item_no", nullable = false, length = 50)
    private String itemNo;

    /**
     * 成衣单价
     */
    @Column(name = "unit_price",nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /**
     * 大货交期日期
     */
    @Column(name = "delivery_date",nullable = false)
    private LocalDate deliveryDate;

    /**
     * 交货地址
     */
    @Column(name = "delivery_address",nullable = false)
    private LocalDate deliveryAddress;

    /**
     * 备注
     */
    @Column(name = "remark",nullable = false)
    private LocalDate remark;

    /**
     * 订单色码数量明细
     */
    @OneToMany(mappedBy = "salesOrderItem")
    private List<SalesOrderColorSizeQty> salesOrderColorSizeQtyList = Lists.newArrayList();

}
