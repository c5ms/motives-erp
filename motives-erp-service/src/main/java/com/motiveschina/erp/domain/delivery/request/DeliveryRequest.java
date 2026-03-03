package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.TransportType;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Table(name = "delivery_request")
@Entity
@Getter
@Setter
@FieldNameConstants
public class DeliveryRequest extends AbstractDomainRoot {

    // 委托编号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private DeliveryGoodType goodType = DeliveryGoodType.BULK;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 船期
    @Column(name = "ship_date")
    private LocalDate shipDate;

    // 相关发票
    @Convert(converter = StringListConverter.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    // 发货人
    @Column(name = "shipper", length = 100)
    private String shipper;

    // 收货人
    @Column(name = "consignee", length = 100)
    private String consignee;

    // 通知人
    @Column(name = "notifier", length = 100)
    private String notifier;

    // 装货联系人
    @Column(name = "loading_contact", length = 100)
    private String loadingContact;

    //起运港
    @Column(name = "port_of_loading", length = 100)
    private String portOfLoading;

    // 目的港
    @Column(name = "port_of_destination", length = 100)
    private String portOfDestination;

    // 总计划数量
    @Column(name = "total_plan_quantity")
    private Integer totalPlanQuantity;

    // 总到仓数量
    @Column(name = "total_stocked_quantity")
    private Integer totalStockedQuantity;

    // 总毛重
    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    // 总净重
    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    // 总箱数（纸箱数）
    @Column(name = "total_boxes")
    private Integer totalCarton;

    // 总体积
    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // 总价值（来自走货计划总价汇总）
    @Column(name = "total_value", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalValue;

    // 运输方式
    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type", length = 30)
    private TransportType transportType;

    // 集装箱规格
    @Column(name = "container_type", length = 100)
    private String containerType;

    // 集装箱数量
    @Column(name = "container_quantity")
    private Integer containerQuantity;

    // 装箱方式
    @Column(name = "packing_description", length = 100)
    private String packingDescription;

    // 装箱顺序
    @Column(name = "packing_sequence")
    private Integer packingSequence;

    // 订舱箱型
    @Enumerated(EnumType.STRING)
    @Column(name = "container_mode", length = 20)
    private ContainerMode containerMode = ContainerMode.LCL;

    // 预排箱号
    @Column(name = "pre_packing_no", length = 100)
    private String prePackingNo;

    // 实际箱号
    @Column(name = "actual_packing_no", length = 100)
    private String actualPackingNo;

    // 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // 订舱 ID
    @Column(name = "delivery_booking_id")
    private Long deliveryBookingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private DeliveryRequestStatus status = DeliveryRequestStatus.DRAFT;


    public void update(Collection<BulkShipment> bulkShipments) {
        if (bulkShipments == null || bulkShipments.isEmpty()) {
            this.totalPlanQuantity = null;
            this.totalStockedQuantity = null;
            this.totalGrossWeight = BigDecimal.ZERO;
            this.totalNetWeight = BigDecimal.ZERO;
            this.totalCarton = null;
            this.totalVolume = BigDecimal.ZERO;
            this.totalValue = BigDecimal.ZERO;
            return;
        }
        this.totalPlanQuantity = bulkShipments.stream()
            .mapToInt(s -> s.getPlanQuantity() != null ? s.getPlanQuantity() : 0)
            .sum();
        this.totalStockedQuantity = bulkShipments.stream()
            .mapToInt(s -> s.getStockedQuantity() != null ? s.getStockedQuantity() : 0)
            .sum();
        this.totalGrossWeight = bulkShipments.stream()
            .map(BulkShipment::getTotalGrossWeight)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalNetWeight = bulkShipments.stream()
            .map(BulkShipment::getTotalNetWeight)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalCarton = bulkShipments.stream()
            .mapToInt(s -> s.getCartonQuantity() != null ? s.getCartonQuantity() : 0)
            .sum();
        this.totalVolume = bulkShipments.stream()
            .map(BulkShipment::getTotalVolume)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalValue = bulkShipments.stream()
            .map(BulkShipment::getTotalAmount)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.invoiceNos = bulkShipments.stream()
            .map(BulkShipment::getInvoiceNo)
            .filter(java.util.Objects::nonNull)
            .toList();
    }

    public boolean canDelete() {
        return this.status == DeliveryRequestStatus.DRAFT;
    }

    public void submit() {
        AssertionUtils.must(this.status == DeliveryRequestStatus.DRAFT, "仅草稿可提交");
        this.status = DeliveryRequestStatus.PENDING;
    }

    public void revoke() {
        AssertionUtils.must(this.status == DeliveryRequestStatus.PENDING, "仅待受理可撤销");
        this.deliveryBookingId = null;
        this.status = DeliveryRequestStatus.DRAFT;
    }

    public void assignTo(Long deliveryBookingId) {
        AssertionUtils.must(this.status == DeliveryRequestStatus.PENDING, "出运委托状态无效");
        this.deliveryBookingId = deliveryBookingId;
        this.status = DeliveryRequestStatus.ONGOING;
    }

    public void unassign() {
        AssertionUtils.must(this.status == DeliveryRequestStatus.ONGOING, "出运委托状态无效");
        this.deliveryBookingId = null;
        this.status = DeliveryRequestStatus.PENDING;
    }
}
