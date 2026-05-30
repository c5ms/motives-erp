package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ContainerMode;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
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

    // 用户输入 出货账户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    // 用户输入 出货线路
    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private BusinessMode businessMode;

    // 规则：根据出货线路自动设置 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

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

    // 用户输入 收货人
    @Column(name = "consignee", length = 100)
    private String consignee;

    // 用户输入 收货人英文
    @Column(name = "consignee_en", length = 100)
    private String consigneeEn;

    // 用户输入 收货人地址
    @Column(name = "consignee_address", length = 200)
    private String consigneeAddress;

    // 收货方类型
    @Enumerated(EnumType.STRING)
    @Column(name = "consignee_type", length = 20)
    private ConsigneeType consigneeType;

    // 收货方客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_customer_id")
    private Customer consigneeCustomer;

    // 收货方工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_factory_id")
    private Factory consigneeFactory;

    // 用户输入 通知人
    @Column(name = "notifier", length = 1000)
    private String notifier;

    // 用户输入 到仓日期
    @Column(name = "warehouse_date")
    private LocalDate warehouseDate;

    // 用户输入 进仓编号
    @Column(name = "warehouse_no", length = 100)
    private String warehouseNo;

    // 用户输入 进仓地址
    @Column(name = "warehouse_address", length = 500)
    private String warehouseAddress;

    // 从出货单同步 付款方式
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    // 从出货单同步 贸易术语
    @Enumerated(EnumType.STRING)
    @Column(name = "incoterms", length = 20)
    private Incoterms incoterms;

    // 用户输入 箱型
    @Column(name = "container_type", length = 50)
    private String containerType;

    // 用户输入 箱量
    @Column(name = "container_quantity")
    private Integer containerQuantity;

    // 用户输入 箱装
    @Enumerated(EnumType.STRING)
    @Column(name = "container_mode", length = 20)
    private ContainerMode containerMode;

    // 用户输入 运输方式
    @Column(name = "transport_type", length = 50)
    private String transportType;

    // 船务确认 实际装箱日期
    @Column(name = "packing_date")
    private LocalDate packingDate;

    // 用户输入 费用分摊方式
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_allocation_method", length = 30)
    private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;

    // 用户输入 订舱说明
    @Column(name = "booking_instruction", length = 1000)
    private String bookingInstruction;

    // 用户输入 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // 预估汇总（从关联出运单汇总）
    @Column(name = "total_estimated_qty")
    private Integer totalEstimatedQty;

    @Column(name = "total_estimated_weight")
    private BigDecimal totalEstimatedWeight;

    @Column(name = "total_estimated_volume")
    private BigDecimal totalEstimatedVolume;

    // 实际汇总（从关联出运单汇总）
    @Column(name = "total_actual_qty")
    private Integer totalActualQty;

    @Column(name = "total_actual_weight")
    private BigDecimal totalActualWeight;

    @Column(name = "total_actual_volume")
    private BigDecimal totalActualVolume;

    // 状态机控制 只能通过方法修改
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShipmentBookingStatus status = ShipmentBookingStatus.DRAFT;

    // 规则：只有草稿可删除
    public boolean canDelete() {
        return this.status.isDraft();
    }

    // 规则：只有草稿可提交
    public void submit() {
        AssertionUtils.must(this.status.isDraft(), "只有草稿可提交");
        this.status = ShipmentBookingStatus.PENDING;
    }

    // 规则：只有待订舱可安排进仓
    public void arrangeWarehouse() {
        AssertionUtils.must(this.status.isPending(), "只有待订舱可安排进仓");
        this.status = ShipmentBookingStatus.WAREHOUSE_ARRANGING;
    }

    // 规则：只有待进仓可确认进仓
    public void confirmWarehoused() {
        AssertionUtils.must(this.status.isWarehouseArranging(), "只有待进仓可确认进仓");
        this.status = ShipmentBookingStatus.WAREHOUSED;
    }

    // 规则：只有已进仓可完成
    public void complete() {
        AssertionUtils.must(this.status.isWarehoused(), "只有已进仓可完成");
        this.status = ShipmentBookingStatus.COMPLETED;
    }

    // 规则：只有待进仓/已进仓/已完成可撤销，按步骤回退
    public void revoke() {
        AssertionUtils.must(
            this.status.isWarehouseArranging() || this.status.isWarehoused() || this.status.isCompleted(),
            "只有待进仓/已进仓/已完成可撤销"
        );
        this.status = switch (this.status) {
            case COMPLETED -> ShipmentBookingStatus.WAREHOUSED;
            case WAREHOUSED -> ShipmentBookingStatus.WAREHOUSE_ARRANGING;
            case WAREHOUSE_ARRANGING -> ShipmentBookingStatus.PENDING;
            default -> this.status;
        };
    }

    public boolean isPending() {
        return this.status.isPending();
    }

    public boolean isWarehouseArranging() {
        return this.status.isWarehouseArranging();
    }

    public boolean isWarehoused() {
        return this.status.isWarehoused();
    }

    public boolean isCompleted() {
        return this.status.isCompleted();
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        // 规则：根据出货线路自动设置货物类型
        if (this.goodType == null && this.businessMode != null) {
            this.goodType = switch (this.businessMode) {
                case MATERIAL_EXPORT_FOR_PRODUCTION, MATERIAL_EXPORT_FOR_SALE -> GoodType.MATERIAL;
                case OVERSEAS_BULK_DELIVERY, DOMESTIC_BULK_EXPORT -> GoodType.BULK;
            };
        }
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
