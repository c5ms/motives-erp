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
import java.time.LocalDate;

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
     * 客户走货船期
     */
    @Column (name = "customer_ship_date")
    private LocalDate customerShipDate;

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

    /**
     * 走货数量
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
     * 包装方式
     */
    @Column(name = "packing_packing", length = 100)
    private String packingPacking;

    /**
     * 备注
     */
    @Column (name = "remark", length = 100)
    private String remark;

}
