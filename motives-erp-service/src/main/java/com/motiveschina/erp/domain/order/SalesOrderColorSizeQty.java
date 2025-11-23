package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "sales_order_color_size_qty")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderColorSizeQty extends AbstractDomainRoot {
    /**
     * 订单号
     */
    @Column (name = "sales_order_id", nullable = false)
    private String salesOrderId;
    /**
     * 颜色
     */
    //todo考虑补充一个色号？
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
