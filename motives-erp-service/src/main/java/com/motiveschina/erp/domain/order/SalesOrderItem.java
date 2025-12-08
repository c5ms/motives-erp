package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Table(name = "sales_order_item",
    indexes = {
        @Index(
            name = "idx_color_and_size",
            columnList = "sales_order_id, type,color,size",
            unique = true
            )
        }
    )
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderItem extends AbstractDomainRoot {

    /**
     * 订单主信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id", nullable = false)
    private SalesOrder salesOrder;

    /**
     *  产品类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private SalesOrderItemType type;

    /**
     *  颜色
     */
    @Column (name = "color", nullable = false, length = 50)
    private String color;

    /**
     * 外文颜色
     */
    @Column (name = "color_en", length = 50)
    private String colorEn;

    /**
     * 色号
     */
    @Column (name = "color_code",length = 50)
    private String colorCode;

    /**
     * 尺码
     */
    @Column (name = "size", nullable = false, length = 50)
    private String size;

    /**
     * 总数量
     */
    @Column (name = "total_quantity", nullable = false)
    private Integer totalQuantity;

    /**
     * 订单数量
     */
    @Column (name = "original_quantity", nullable = false)
    private Integer originalQuantity;

    /**
     * 加裁数量（存在负值）
     */
    @Column (name = "cuttingQuantity")
    private Integer cuttingQuantity;

    /**
     * 加裁率
     */
    @Column (name = "cutting_rate")
    private BigDecimal cuttingRate = BigDecimal.ZERO;

    /**
     * 样品类型名称
     */
    @Column (name = "name", length = 50)
    private String name;

    /**
     * 是否收费
     */
    @Column (name = "is_charge")
    private Boolean isCharge = true;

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

    public void calculateQuantityAndRate() {
        this.cuttingQuantity = this.cuttingQuantity == null ? 0 : this.cuttingQuantity;
        this.totalQuantity = this.originalQuantity + this.cuttingQuantity;
        this.cuttingRate = BigDecimal.valueOf(this.cuttingQuantity)
            .divide(BigDecimal.valueOf(this.originalQuantity), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
    }

}
