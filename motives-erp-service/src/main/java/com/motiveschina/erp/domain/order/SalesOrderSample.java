package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

@Table(name = "sales_order_sample")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderSample extends AbstractDomainRoot {

    /**
     * 订单主信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id", nullable = false)
    private SalesOrder salesOrder;

    /**
     * 样品类型
     */
    @Column (name = "name", nullable = false, length = 50)
    private String name;

    /**
     * 交付时间
     */
    @Column (name = "delivery_time", length = 50)
    private LocalDate deliveryTime;

    /**
     * 备注
     */
    @Column (name = "remark", length = 100)
    private String remark;

    /**
     *  颜色
     */
    @Column (name = "color", nullable = false, length = 50)
    private String color;

    /**
     * 尺码
     */
    @Column (name = "size", nullable = false, length = 50)
    private String size;

    /**
     * 数量
     */
    @Column (name = "quantity", nullable = false)
    private Integer quantity;

}
