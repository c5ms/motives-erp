package com.motiveschina.erp.domain.bulk.shipment;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHead;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.TransportType;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Table(name = "bulk_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipment extends AbstractDomainRoot {

    // 出货单号（系统生成，规则同大货订单单号）
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", length = 50)
    private OrderNo no;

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

    // 业务状态：DRAFT=草稿中，EFFECTIVE=已走货
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private BulkShipmentStatus status = BulkShipmentStatus.DRAFT;


    // 是否最后一票走货（该产线最后一次走货）
    @Column(name = "is_final", columnDefinition = "boolean default false")
    private Boolean isFinal = false;

    // 是否已做成本
    @Column(name = "is_cost", columnDefinition = "boolean default false")
    private Boolean isCost = false;

    // 是否已完成加工费结算
    @Column(name = "is_settled", columnDefinition = "boolean default false")
    private Boolean isSettled = false;

    // 成本单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_id")
    private BulkShipmentCost cost;

    // 物料成本（从 BulkMaterialCost 汇总）
    @Column(name = "material_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCost = BigDecimal.ZERO;

    // 加工成本
    @Column(name = "processing_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCost = BigDecimal.ZERO;

    // 运输成本
    @Column(name = "shipping_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippingCost = BigDecimal.ZERO;

    // 总成本
    @Column(name = "total_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCost = BigDecimal.ZERO;

    // 货币
    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "settlement_id")
    private Long settlementId;

    @Column(name = "settled_qty")
    private Integer settledQty;

    @Column(name = "settled_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledUnitPrice;

    @Column(name = "settled_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledAmount;

    @Column(name = "total_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalFeeAmount = BigDecimal.ZERO;

    @Column(name = "invoice_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoiceUnitPrice;

    @Column(name = "settlement_remark", length = 200)
    private String settlementRemark;

    // 出货明细
    @OneToMany(mappedBy = "bulkShipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkShipmentItem> items = new ArrayList<>();

    public void ship() {
        AssertionUtils.must(this.status == BulkShipmentStatus.DRAFT, "仅草稿可提交走货");
        this.status = BulkShipmentStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == BulkShipmentStatus.EFFECTIVE, "仅已走货可撤销");
        AssertionUtils.must(this.cost == null, "已做成本单不可撤销");
        AssertionUtils.must(this.deliveryBookingId == null, "已绑定订舱的走货计划不可撤销");
        this.deliveryRequestId = null;
        this.status = BulkShipmentStatus.DRAFT;
    }

    public void tidy() {
        this.shipQuantity = this.items.stream()
            .mapToInt(item -> item.getShipQuantity() != null ? item.getShipQuantity() : 0)
            .sum();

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

    public Optional<BulkShipmentItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst();
    }

    public BulkShipmentItem createNewItem() {
        var item = new BulkShipmentItem();
        item.setBulkShipment(this);
        this.items.add(item);
        return item;
    }

    public void removeItems(List<Long> itemIds) {
        this.items.removeIf(item -> itemIds.contains(item.getId()));
        this.tidy();
    }

    public void calculateTotalCost() {
        this.totalCost = NumberUtil.add(
            this.materialCost,
            this.processingCost,
            this.shippingCost
        );
    }

    public void settle(BigDecimal unitPrice, BigDecimal totalFeeAmount, String remark) {
        this.settledQty = this.shipQuantity;
        this.settledUnitPrice = unitPrice;
        this.settlementRemark = remark;
        this.totalFeeAmount = totalFeeAmount != null ? totalFeeAmount : BigDecimal.ZERO;
        calculateSettlementAmount();
    }

    public void markSettled() {
        this.isSettled = true;
    }

    public void revokeSettlement() {
        this.settlementId = null;
        this.settledQty = null;
        this.settledUnitPrice = null;
        this.settledAmount = null;
        this.totalFeeAmount = BigDecimal.ZERO;
        this.invoiceUnitPrice = null;
        this.settlementRemark = null;
        this.isSettled = false;
    }

    public void calculateSettlementAmount() {
        if (settledQty != null && settledQty > 0 && settledUnitPrice != null) {
            settledAmount = settledUnitPrice.multiply(BigDecimal.valueOf(settledQty));
        }
        if (settledQty != null && settledQty > 0 && settledAmount != null) {
            BigDecimal total = settledAmount.add(totalFeeAmount != null ? totalFeeAmount : BigDecimal.ZERO);
            invoiceUnitPrice = total.divide(BigDecimal.valueOf(settledQty), DomainConstants.INVOICE_UNIT_PRICE_SCALE, java.math.RoundingMode.HALF_UP);
        }
    }

}
