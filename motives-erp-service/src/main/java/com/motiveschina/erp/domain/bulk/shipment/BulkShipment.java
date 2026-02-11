package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.model.TransportType;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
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

    // 编号
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    // 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 订单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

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

    // 价格条款（如FOB、CIF）
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    // 生产排产ID
    @Column(name = "production_schedule_id")
    private Long productionScheduleId;

    // 出运委托ID（关联 delivery_request）
    @Column(name = "delivery_request_id")
    private Long deliveryRequestId;

    // 订舱ID（关联 delivery_booking）
    @Column(name = "delivery_booking_id")
    private Long deliveryBookingId;

    // 走货数量
    @Column(name = "quantity")
    private Integer quantity;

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

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private BulkShipmentStatus status = BulkShipmentStatus.DRAFT;

    public boolean isCompleted() {
        return this.customer != null && this.bulkOrder != null;
    }

    public boolean canDelete() {
        return this.status == BulkShipmentStatus.DRAFT;
    }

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

    // 根据单件毛重/净重与数量、订单单价，自动计算总毛重、总净重、总价
    public void tidy() {
        if (quantity != null && quantity > 0) {
            var qty = BigDecimal.valueOf(quantity);
            if (grossWeight != null) {
                totalGrossWeight = grossWeight.multiply(qty);
            }
            if (netWeight != null) {
                totalNetWeight = netWeight.multiply(qty);
            }
        }
        if (bulkOrder != null && bulkOrder.getUnitPrice() != null && quantity != null && quantity > 0) {
            totalAmount = bulkOrder.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
        }
    }

}
