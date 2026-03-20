package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHead;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.TransportType;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "bulk_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipment extends AbstractDomainRoot {

    // 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 款式信息
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 订单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 出货工厂（从排产读取并持久化）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outbound_factory_id")
    private Factory outboundFactory;

    // 接单工厂（从大货订单读取并持久化）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taking_factory_id")
    private Factory takingFactory;

    // 手册工厂（从大货排产读取并持久化）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_factory_id")
    private Factory emlFactory;

    // 发票号
    @Column(name = "invoice_no", length = 50)
    private String invoiceNo;

    // 走货日期
    @Column(name = "ship_date")
    private LocalDate shipDate;

    // 付款方式
    @Column(name = "payment_method", length = 20)
    private String paymentMethod;

    // 运输类型
    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type", length = 30)
    private TransportType transportType;

    // 价格条款（如 FOB、CIF）
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    // 大货排产（多对一）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    // 加贸手册
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_head_id")
    private SasNptsEmlHead emlHead;

    // 手册项号
    @Column(name = "eml_item_no")
    private Integer emlItemNo;

    // 出运委托 ID（关联 delivery_request）
    @Column(name = "delivery_request_id")
    private Long deliveryRequestId;

    // 订舱 ID（关联 delivery_booking）
    @Column(name = "delivery_booking_id")
    private Long deliveryBookingId;

    // 报关委托 ID（关联 cus_exp_request）
    @Column(name = "cus_exp_request_id")
    private Long cusExpRequestId;

    // 报关受理 ID（关联 cus_exp_dec）
    @Column(name = "cus_exp_dec_id")
    private Long cusExpDecId;

    // 走货数量
    @Column(name = "ship_quantity")
    private Integer shipQuantity = 0;

    // 到仓数量
    @Column(name = "stocked_quantity")
    private Integer stockedQuantity = 0;

    // 单件毛重
    @Column(name = "gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal grossWeight;

    // 单件净重
    @Column(name = "net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal netWeight;

    // 总毛重（单件毛重×数量，tidy 自动计算）
    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    // 总净重（单件净重×数量，tidy 自动计算）
    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    // 总体积
    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // 挂法
    @Column(name = "hanging_method", length = 100)
    private String hangingMethod;

    // 纸箱箱型
    @Column(name = "carton_type", length = 100)
    private String cartonType;

    // 纸箱数量
    @Column(name = "carton_quantity")
    private Integer cartonQuantity;

    // 总价（订单单价×数量，tidy 自动计算）
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    // 包装方式
    @Column(name = "packing_packing", length = 100)
    private String packing;

    // 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // 品牌
    @Column(name = "brand", length = 100)
    private String brand;

    // 境内货源地
    @Column(name = "inland_origin", length = 100)
    private String inlandOrigin;

    // 项号
    @Column(name = "item_no")
    private Integer itemNo;

    // 运输状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private BulkShipmentStatus status = BulkShipmentStatus.DRAFT;


    // 是否最后一票走货（该产线最后一次走货）
    @Column(name = "is_final", columnDefinition = "boolean default false")
    private Boolean isFinal = false;

    // 是否已到仓（表示指定的仓库已收到货物）
    @Column(name = "is_stocked", columnDefinition = "boolean default false")
    private Boolean isStocked = false;

    public void requestDelivery(Long requestId) {
        AssertionUtils.must(this.status == BulkShipmentStatus.DRAFT, "仅草稿状态可申请出运");
        this.deliveryRequestId = requestId;
        this.status = BulkShipmentStatus.REQUESTED;
    }

    public void cancelDelivery() {
        this.deliveryRequestId = null;
        this.deliveryBookingId = null;
        this.status = BulkShipmentStatus.DRAFT;
    }

    public void tidy() {
        if (shipQuantity != null && shipQuantity > 0) {
            var qty = BigDecimal.valueOf(shipQuantity);
            if (grossWeight != null) {
                totalGrossWeight = grossWeight.multiply(qty);
            }
            if (netWeight != null) {
                totalNetWeight = netWeight.multiply(qty);
            }
        }
        if (bulkOrder != null && bulkOrder.getUnitPrice() != null && shipQuantity != null && shipQuantity > 0) {
            totalAmount = bulkOrder.getUnitPrice().multiply(BigDecimal.valueOf(shipQuantity));
        }
    }

}
