package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "sales_order_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderItem extends AbstractDomainRoot {

    /**
     * 订单主信息ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id", nullable = false,referencedColumnName = "id")
    private String salesOrderId;


    /**
     * 大货颜色
     */
    @Column (name = "color", nullable = false, length = 50)
    private String color;

    /**
     * 外文颜色
     */
    @Column (name = "color_en", nullable = false, length = 50)
    private String colorEn;

    /**
     * 色号
     */
    @Column (name = "color_code", nullable = false, length = 50)
    private String colorCode;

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
