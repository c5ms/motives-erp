package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.model.ContainerMode;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.TransportType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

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

    // ====== 业务归纳点 ======

    // 用户输入 交易对手、利润账交易对手、DeliveryBooking过滤
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Company buyer;

    // 从Shipment继承 submit时锁定 成本账归属、利润账归属
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Company seller;

    // submit时判定 用于账目生成和查询过滤
    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private BusinessMode businessMode;

    // ====== 基本信息 ======

    // 委托编号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private DeliveryGoodType goodType = DeliveryGoodType.BULK;

    // 报关模式
    @Enumerated(EnumType.STRING)
    @Column(name = "trade_mode", length = 30)
    private DeliveryTradeMode tradeMode = DeliveryTradeMode.EXPORT;

    // 价格条款（FOB、CIF等），创建时必填，提交后不可修改
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 船期
    @Column(name = "ship_date")
    private LocalDate shipDate;

    // 走货发票号（物料可手工维护，大货来自走货计划汇总的首条）
    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    // 相关发票
    @Type(JsonType.class)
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

    // ====== 报关地理信息 ======

    // 申报地海关（4位海关代码）
    @Column(name = "custom_master", length = 4)
    private String customMaster;

    // 进出境海关（4位海关代码）
    @Column(name = "ie_custom", length = 4)
    private String ieCustom;

    // 启运国/运抵国（6位国家代码）
    @Column(name = "trade_country", length = 6)
    private String tradeCountry;

    // 经停港/指运港（12位港口代码）
    @Column(name = "distinate_port", length = 12)
    private String distinatePort;

    // 入境/出境口岸（16位口岸代码）
    @Column(name = "enty_port_code", length = 16)
    private String entyPortCode;

    // 总毛重
    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    // 总净重
    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    // 总纸箱数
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

    // 报关受理 ID
    @Column(name = "customs_declaration_id")
    private Long customsDeclarationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private DeliveryRequestStatus status = DeliveryRequestStatus.DRAFT;

    // 物流处理状态
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", length = 20)
    private CompleteStatus deliveryStatus = CompleteStatus.PENDING;

    // 报关处理状态
    @Enumerated(EnumType.STRING)
    @Column(name = "customs_status", length = 20)
    private CompleteStatus customsStatus = CompleteStatus.PENDING;


    public void update(Collection<BulkShipment> bulkShipments) {
        if (bulkShipments == null || bulkShipments.isEmpty()) {
            this.totalGrossWeight = BigDecimal.ZERO;
            this.totalNetWeight = BigDecimal.ZERO;
            this.totalCarton = null;
            this.totalVolume = BigDecimal.ZERO;
            this.totalValue = BigDecimal.ZERO;
            return;
        }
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
        // 兼容字段：取首条走货发票号
        this.invoiceNo = this.invoiceNos != null && !this.invoiceNos.isEmpty() ? this.invoiceNos.get(0) : null;
    }

    public void updateFromMaterialShipments(Collection<MaterialShipment> materialShipments) {
        if (materialShipments == null || materialShipments.isEmpty()) {
            this.totalGrossWeight = BigDecimal.ZERO;
            this.totalNetWeight = BigDecimal.ZERO;
            this.totalCarton = null;
            this.totalVolume = BigDecimal.ZERO;
            this.totalValue = BigDecimal.ZERO;
            this.invoiceNos = new ArrayList<>();
            return;
        }
        this.totalGrossWeight = materialShipments.stream()
            .map(MaterialShipment::getTotalGrossWeight)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalNetWeight = materialShipments.stream()
            .map(MaterialShipment::getTotalNetWeight)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalCarton = null;
        this.totalVolume = materialShipments.stream()
            .map(MaterialShipment::getTotalVolume)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalValue = materialShipments.stream()
            .map(MaterialShipment::getTotalAmount)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.invoiceNos = new ArrayList<>();
    }

    public boolean canDelete() {
        return this.status == DeliveryRequestStatus.DRAFT;
    }

    public void submit() {
        AssertionUtils.must(this.status == DeliveryRequestStatus.DRAFT, "仅草稿可提交");
        this.status = DeliveryRequestStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == DeliveryRequestStatus.EFFECTIVE, "仅生效可撤销");
        AssertionUtils.must(this.deliveryStatus == CompleteStatus.PENDING && this.customsStatus == CompleteStatus.PENDING, "已分配不可撤销");
        this.deliveryBookingId = null;
        this.customsDeclarationId = null;
        this.status = DeliveryRequestStatus.DRAFT;
    }

    public void assignTo(Long deliveryBookingId) {
        AssertionUtils.must(this.status == DeliveryRequestStatus.EFFECTIVE, "只有生效状态可添加到订舱单");
        AssertionUtils.must(this.deliveryStatus == CompleteStatus.PENDING, "物流状态已非待分配");
        this.deliveryBookingId = deliveryBookingId;
        this.deliveryStatus = CompleteStatus.ONGOING;
    }

    public void unassignDelivery() {
        AssertionUtils.must(this.deliveryBookingId != null, "订舱单未关联");
        this.deliveryBookingId = null;
        this.deliveryStatus = CompleteStatus.PENDING;
    }

    public void completeDelivery() {
        AssertionUtils.must(this.deliveryStatus == CompleteStatus.ONGOING, "物流状态非执行中");
        this.deliveryStatus = CompleteStatus.COMPLETED;
    }

    public void assignToCustomsDeclaration(Long customsDeclarationId) {
        AssertionUtils.must(this.status == DeliveryRequestStatus.EFFECTIVE, "只有生效状态可添加到报关受理");
        AssertionUtils.must(this.customsStatus == CompleteStatus.PENDING, "报关状态已非待分配");
        this.customsDeclarationId = customsDeclarationId;
        this.customsStatus = CompleteStatus.ONGOING;
    }

    public void unassignCustomsDeclaration() {
        AssertionUtils.must(this.customsDeclarationId != null, "报关受理未关联");
        this.customsDeclarationId = null;
        this.customsStatus = CompleteStatus.PENDING;
    }

    public void completeCustoms() {
        AssertionUtils.must(this.customsStatus == CompleteStatus.ONGOING, "报关状态非执行中");
        this.customsStatus = CompleteStatus.COMPLETED;
    }
}
