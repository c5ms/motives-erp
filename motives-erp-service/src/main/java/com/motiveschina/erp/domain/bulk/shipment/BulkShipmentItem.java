package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "bulk_shipment_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentItem extends AbstractDomainRoot {

    /**
     * 大货出运
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private BulkShipment bulkShipment;

    /**
     * 大货订单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    /**
     * 加工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 生产排产ID
     */
    @Column(name = "production_schedule_id")
    private Long productionScheduleId;

    // todo 贸易方式需要归拢到报关业务

    /**
     * 数量
     */
    @Column (name = "quantity")
    private Integer quantity;

    /**
     * 商标
     */
    @Column (name = "trademark", length = 50)
    private String trademark;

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
