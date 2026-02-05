package com.motiveschina.erp.domain.logistics.order;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "shipment_order_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentOrderItem extends AbstractDomainRoot {

    /**
     * 大货出运
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_order_id")
    private ShipmentOrder shipmentOrder;


    /**
     * 大货出运Id
     */

    @Column(name = "bulk_shipment_id")
    private Long bulkShipmentId;

    // todo 贸易方式需要归拢到报关业务

    /**
     * 数量
     */
    @Column (name = "quantity")
    private Integer quantity;

    /**
     * 毛重
     */
    @Column (name = "gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal grossWeight;


    /**
     * 净重
     */
    @Column (name = "net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal netWeight;

    /**
     * 箱数
     */
    @Column (name = "boxes")
    private Integer boxes;

    /**
     * 长
     */
    @Column (name = "length", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal length;

    /**
     * 宽
     */
    @Column (name = "width", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal width;

    /**
     * 高
     */
    @Column (name = "height", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal height;

    /**
     * 体积
     */
    @Column (name = "volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal volume;

    /**
     * 备注
     */
    @Column (name = "remark", length = 100)
    private String remark;

}
