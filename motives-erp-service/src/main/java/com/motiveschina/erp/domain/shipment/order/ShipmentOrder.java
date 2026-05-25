package com.motiveschina.erp.domain.shipment.order;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.*;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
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

/**
 * 出运单
 * <p>
 * 业务定位： 表达了一次出货的单据，有业务人员发起，船务部门处理
 */
@Table(name = "shipment_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentOrder extends AbstractDomainRoot {

    // ====== 公共信息 ======

    // 委托编号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    // 价格条款（FOB、CIF等），创建时必填，提交后不可修改
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 交付日期（公共输入字段）
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    // 走货发票号（物料可手工维护，大货来自走货计划汇总的首条）
    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    // 相关发票
    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    // 起运港（共用）
    @Column(name = "port_of_loading", length = 100)
    private String portOfLoading;

    // 目的港（共用）
    @Column(name = "port_of_destination", length = 100)
    private String portOfDestination;

    // 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // ====== 物流补充信息 ======

    // 发货人
    @Column(name = "shipper", length = 100)
    private String shipper;

    // 收货人
    @Column(name = "consignee", length = 100)
    private String consignee;

    // 收货人地址
    @Column(name = "consignee_address", length = 200)
    private String consigneeAddress;

    // 通知人
    @Column(name = "notifier", length = 100)
    private String notifier;

    // 装货联系人
    @Column(name = "loading_contact", length = 100)
    private String loadingContact;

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

    // ====== 报关补充信息 ======

    // 买方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Company buyer;

    // 卖方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Company seller;

    // 报关类型
    @Enumerated(EnumType.STRING)
    @Column(name = "customs_type", length = 30)
    private CustomsType customsType = CustomsType.EXPORT;

    // submit时判定 用于账目生成和查询过滤
    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private BusinessMode businessMode;

    // 申报地海关（4位海关代码）
    @Column(name = "custom_master", length = 4)
    private String customMaster;

    // 进出境海关（4位海关代码）
    @Column(name = "ie_custom", length = 4)
    private String ieCustom;

    // 启运国（出口场景：货物启运国，6位国家代码）
    @Column(name = "departure_country", length = 6)
    private String departureCountry;

    // 目的国（出口场景：货物运抵国，6位国家代码）
    @Column(name = "destination_country", length = 6)
    private String destinationCountry;

    // 报关日期（报关补充信息）
    @Column(name = "customs_date")
    private LocalDate customsDate;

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

    // ====== 系统字段 ======

    // 物流受理 ID
    @Column(name = "logistics_acceptance_id")
    private Long logisticsAcceptanceId;

    // 关务受理 ID
    @Column(name = "customs_acceptance_id")
    private Long customsAcceptanceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShipmentOrderStatus status = ShipmentOrderStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "shipment_progress", length = 20)
    private ShipmentProgress shipmentProgress = ShipmentProgress.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "customs_progress", length = 20)
    private CustomsProgress customsProgress = CustomsProgress.NA;

    // 是否需要报关，默认false
    @Column(name = "need_customs", nullable = false)
    private Boolean needCustoms = false;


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
            .map(AmountUtil::roundMoney)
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
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.invoiceNos = new ArrayList<>();
    }

    public boolean canDelete() {
        return this.status == ShipmentOrderStatus.DRAFT;
    }

    public void submit() {
        AssertionUtils.must(this.status == ShipmentOrderStatus.DRAFT, "仅草稿可提交");
        this.status = ShipmentOrderStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == ShipmentOrderStatus.EFFECTIVE, "仅生效可撤销");
        this.logisticsAcceptanceId = null;
        this.customsAcceptanceId = null;
        this.status = ShipmentOrderStatus.DRAFT;
    }

    public void assignTo(Long logisticsAcceptanceId) {
        AssertionUtils.must(this.status == ShipmentOrderStatus.EFFECTIVE, "只有生效状态可添加到订舱单");
        AssertionUtils.must(this.shipmentProgress == ShipmentProgress.PENDING, "物流状态已非待分配");
        this.logisticsAcceptanceId = logisticsAcceptanceId;
        this.shipmentProgress = ShipmentProgress.ONGOING;
    }

    public void unassignDelivery() {
        AssertionUtils.must(this.logisticsAcceptanceId != null, "订舱单未关联");
        this.logisticsAcceptanceId = null;
        this.shipmentProgress = ShipmentProgress.PENDING;
    }

    public void completeDelivery() {
        AssertionUtils.must(this.shipmentProgress == ShipmentProgress.ONGOING, "物流状态非执行中");
        this.shipmentProgress = ShipmentProgress.COMPLETED;
    }

    public void assignToCustomsAcceptance(Long customsAcceptanceId) {
        AssertionUtils.must(this.status == ShipmentOrderStatus.EFFECTIVE, "只有生效状态可添加到关务受理");
        AssertionUtils.must(this.customsProgress == CustomsProgress.PENDING, "报关状态已非待分配");
        this.customsAcceptanceId = customsAcceptanceId;
        this.customsProgress = CustomsProgress.ONGOING;
    }

    public void unassignCustomsAcceptance() {
        AssertionUtils.must(this.customsAcceptanceId != null, "关务受理未关联");
        this.customsAcceptanceId = null;
        this.customsProgress = CustomsProgress.PENDING;
    }

    public void completeCustoms() {
        AssertionUtils.must(this.customsProgress == CustomsProgress.ONGOING, "报关状态非执行中");
        this.customsProgress = CustomsProgress.COMPLETED;
    }

    public void uncompleteCustoms() {
        AssertionUtils.must(this.customsProgress == CustomsProgress.COMPLETED, "报关状态非已完成");
        this.customsProgress = CustomsProgress.ONGOING;
    }

    public void determineBusinessMode() {
        var seller = this.seller;
        var tradeMode = this.customsType;
        var buyer = this.buyer;

        if (tradeMode != CustomsType.EXPORT) {
            this.businessMode = BusinessMode.OTHER;
            return;
        }

        if (this.goodType == GoodType.MATERIAL) {
            if (seller != null && seller.isDomestic() && buyer != null && buyer.isOverseas()) {
                this.businessMode = BusinessMode.DOMESTIC_PURCHASE_EXPORT;
                return;
            }
        } else {
            boolean sellerOverseas = seller != null && Boolean.TRUE.equals(seller.getIsOverseas());
            this.businessMode = sellerOverseas ? BusinessMode.OVERSEAS_SHIPMENT : BusinessMode.DOMESTIC_SHIPMENT;
            return;
        }

        this.businessMode = BusinessMode.OTHER;
    }

    public void inferProgressFromMaterials(Collection<MaterialShipment> shipments) {
        // 规则：出运委托一旦创建，shipmentProgress 必须为 PENDING
        this.shipmentProgress = ShipmentProgress.PENDING;

        // 规则：报关状态由 needCustoms 直接控制
        this.customsProgress = Boolean.TRUE.equals(this.needCustoms)
            ? CustomsProgress.PENDING : CustomsProgress.NA;
    }

    public void inferProgressFromBulks(Collection<BulkShipment> bulkShipments) {
        // 规则：出运委托一旦创建，shipmentProgress 必须为 PENDING
        this.shipmentProgress = ShipmentProgress.PENDING;

        // 规则：报关状态由 needCustoms 直接控制
        this.customsProgress = Boolean.TRUE.equals(this.needCustoms)
            ? CustomsProgress.PENDING : CustomsProgress.NA;
    }
}
