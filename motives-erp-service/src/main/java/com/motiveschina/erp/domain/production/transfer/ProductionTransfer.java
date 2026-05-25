package com.motiveschina.erp.domain.production.transfer;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 生产调厂申请
 * 用于处理生产订单更换工厂的申请流程
 */
@Entity
@Table(name = "production_transfer")
@Getter
@Setter
@FieldNameConstants
public class ProductionTransfer extends AbstractDomainRoot {

    /**
     * 调厂申请单号
     */
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    /**
     * 原排产（关联的生产订单）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_schedule_id")
    private ProductionSchedule fromSchedule;

    /**
     * 新排产（整单调厂时创建）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_schedule_id")
    private ProductionSchedule toSchedule;

    /**
     * 大货订单（冗余存储）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    /**
     * 客户（冗余存储）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 款式（冗余存储）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;


    /**
     * 原工厂（从排产中获取，冗余存储用于历史记录）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_factory_id")
    private Factory fromFactory;

    /**
     * 目标工厂（申请转入的工厂）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_factory_id")
    private Factory toFactory;

    /**
     * 调厂模式：全部/部分
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_mode", length = 20)
    private ProductionTransferMode transferMode;

    /**
     * 调厂原因（文本输入）
     */
    @Column(name = "transfer_reason", length = 200)
    private String transferReason;

    /**
     * 新工厂交期
     */
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    /**
     * 新加工单价
     */
    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    /**
     * 币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 加工贸易手册
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_head_id")
    private SasNptsEmlHead emlHead;

    /**
     * 额外调厂费用
     */
    @Column(name = "extra_transfer_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraTransferAmount = BigDecimal.ZERO;

    /**
     * 申请状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ProductionTransferStatus status = ProductionTransferStatus.DRAFT;

}
