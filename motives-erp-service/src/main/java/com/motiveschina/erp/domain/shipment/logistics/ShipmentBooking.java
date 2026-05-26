package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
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
import java.util.List;

/**
 * 出运订舱单
 * 定位：领域层核心实体
 */
@Table(name = "shipment_booking")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentBooking extends AbstractDomainRoot {

    // 用户输入 唯一编号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 用户输入 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 用户输入 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    // 用户输入 产品名称
    @Column(name = "product_name", length = 200)
    private String productName;

    // 用户输入 产品名称英文
    @Column(name = "product_name_en", length = 200)
    private String productNameEn;

    // 用户输入 发票号列表
    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    // 用户输入 费用列表
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShipmentFee> fees = new ArrayList<>();

    // 用户输入 起运港
    @Column(name = "port_of_loading", length = 100)
    private String portOfLoading;

    // 用户输入 目的港
    @Column(name = "port_of_destination", length = 100)
    private String portOfDestination;

    // 用户输入 收货方类型
    @Enumerated(EnumType.STRING)
    @Column(name = "consignee_type", length = 20)
    private ConsigneeType consigneeType;

    // 用户输入 收货方客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_customer_id")
    private Customer consigneeCustomer;

    // 用户输入 收货方工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_factory_id")
    private Factory consigneeFactory;

    // 用户输入 收货人
    @Column(name = "consignee", length = 100)
    private String consignee;

    // 用户输入 收货人英文
    @Column(name = "consignee_en", length = 100)
    private String consigneeEn;

    // 用户输入 收货人地址
    @Column(name = "consignee_address", length = 200)
    private String consigneeAddress;

    // 用户输入 通知人
    @Column(name = "notifier", length = 100)
    private String notifier;

    // 用户输入 装运联系人
    @Column(name = "loading_contact", length = 100)
    private String loadingContact;

    // 用户输入 计划入仓日期
    @Column(name = "warehouse_date")
    private LocalDate warehouseDate;

    // 用户输入 计划交货日期
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    // 用户输入 柜型
    @Column(name = "container_type", length = 50)
    private String containerType;

    // 用户输入 柜量
    @Column(name = "container_quantity")
    private Integer containerQuantity;

    // 用户输入 运输方式
    @Column(name = "transport_type", length = 50)
    private String transportType;

    // 用户输入 预估总数量
    @Column(name = "total_estimated_qty")
    private Integer totalEstimatedQty;

    // 用户输入 预估总重量
    @Column(name = "total_estimated_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalEstimatedWeight;

    // 用户输入 预估总体积
    @Column(name = "total_estimated_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalEstimatedVolume;

    // 用户输入或船务确认 实际总数量
    @Column(name = "total_actual_qty")
    private Integer totalActualQty;

    // 用户输入或船务确认 实际总重量
    @Column(name = "total_actual_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalActualWeight;

    // 用户输入或船务确认 实际总体积
    @Column(name = "total_actual_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalActualVolume;

    // 船务确认 实际装箱日期
    @Column(name = "packing_date")
    private LocalDate packingDate;

    // 用户输入 费用分摊方式
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_allocation_method", length = 30)
    private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;

    // 用户输入 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // 状态机控制 只能通过方法修改
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShipmentBookingStatus status = ShipmentBookingStatus.DRAFT;

    // 规则：只有草稿可删除
    public boolean canDelete() {
        return this.status == ShipmentBookingStatus.DRAFT;
    }

    // 规则：只有草稿可提交
    public void submit() {
        AssertionUtils.must(this.status == ShipmentBookingStatus.DRAFT, "只有草稿可提交");
        this.status = ShipmentBookingStatus.SUBMITTED;
    }

    // 规则：只有已提交可撤销
    public void revoke() {
        AssertionUtils.must(this.status == ShipmentBookingStatus.SUBMITTED, "只有已提交可撤销");
        this.status = ShipmentBookingStatus.DRAFT;
    }

    // 规则：只有已提交可受理
    public void accept() {
        AssertionUtils.must(this.status == ShipmentBookingStatus.SUBMITTED, "只有已提交可受理");
        this.status = ShipmentBookingStatus.BOOKING;
    }

    // 规则：只有订舱中可确认订舱
    public void confirm() {
        AssertionUtils.must(this.status == ShipmentBookingStatus.BOOKING, "只有订舱中可确认订舱");
        this.status = ShipmentBookingStatus.BOOKED;
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.goodType == null) {
            this.goodType = GoodType.BULK;
        }
        if (this.status == null) {
            this.status = ShipmentBookingStatus.DRAFT;
        }
        if (this.feeAllocationMethod == null) {
            this.feeAllocationMethod = FeeAllocationMethod.VOLUME;
        }
    }
}