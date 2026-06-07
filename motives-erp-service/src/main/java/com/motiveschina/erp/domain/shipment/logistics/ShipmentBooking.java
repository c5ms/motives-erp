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

@Table(name = "shipment_booking")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentBooking extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private BusinessMode businessMode;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShipmentFee> fees = new ArrayList<>();

    @Column(name = "port_of_loading", length = 100)
    private String portOfLoading;

    @Column(name = "port_of_destination", length = 100)
    private String portOfDestination;

    @Column(name = "consignee", length = 100)
    private String consignee;

    @Column(name = "consignee_en", length = 100)
    private String consigneeEn;

    @Column(name = "consignee_address", length = 200)
    private String consigneeAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "consignee_type", length = 20)
    private ConsigneeType consigneeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_customer_id")
    private Customer consigneeCustomer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_factory_id")
    private Factory consigneeFactory;

    // 用户输入 最终客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "final_customer_id")
    private Customer finalCustomer;

    @Column(name = "notifier", length = 1000)
    private String notifier;

    @Column(name = "warehouse_date")
    private LocalDate warehouseDate;

    @Column(name = "warehouse_no", length = 100)
    private String warehouseNo;

    @Column(name = "warehouse_address", length = 500)
    private String warehouseAddress;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "incoterms", length = 20)
    private Incoterms incoterms;

    @Column(name = "container_type", length = 50)
    private String containerType;

    @Column(name = "container_quantity")
    private Integer containerQuantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "container_mode", length = 20)
    private ContainerMode containerMode;

    @Column(name = "transport_type", length = 50)
    private String transportType;

    @Column(name = "packing_date")
    private LocalDate packingDate;

    @Column(name = "bill_of_lading_no", length = 50)
    private String billOfLadingNo;

    @Column(name = "departure_date")
    private LocalDate departureDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_allocation_method", length = 30)
    private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;

    @Column(name = "booking_instruction", length = 1000)
    private String bookingInstruction;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Column(name = "total_estimated_qty")
    private Integer totalEstimatedQty;

    @Column(name = "total_estimated_weight")
    private BigDecimal totalEstimatedWeight;

    @Column(name = "total_estimated_volume")
    private BigDecimal totalEstimatedVolume;

    @Column(name = "total_actual_qty")
    private Integer totalActualQty;

    @Column(name = "total_actual_weight")
    private BigDecimal totalActualWeight;

    @Column(name = "total_actual_volume")
    private BigDecimal totalActualVolume;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShipmentBookingStatus status = ShipmentBookingStatus.PENDING;

    public boolean canDelete() {
        return !this.status.isCompleted();
    }

    public boolean canEdit() {
        return !this.status.isCompleted();
    }

    public boolean canEditWarehouseFields() {
        return this.status.isWarehousing() || this.status.isWarehoused();
    }

    public boolean canEditFees() {
        return this.status.isWarehoused();
    }

    public boolean canLinkShipmentOrders() {
        return this.status.isPending() || this.status.isWarehousing();
    }

    public void arrangeWarehouse() {
        AssertionUtils.must(this.status.isPending(), "只有待订舱可安排进仓");
        this.status = ShipmentBookingStatus.WAREHOUSING;
    }

    public void confirmWarehoused() {
        AssertionUtils.must(this.status.isWarehousing(), "只有待进仓可确认进仓");
        this.status = ShipmentBookingStatus.WAREHOUSED;
    }

    public void complete() {
        AssertionUtils.must(this.status.isWarehoused(), "只有已进仓可完成");
        this.status = ShipmentBookingStatus.COMPLETED;
    }

    public void revoke() {
        AssertionUtils.must(
            this.status.isWarehousing() || this.status.isWarehoused() || this.status.isCompleted(),
            "只有待进仓/已进仓/已完成可撤销"
        );
        this.status = switch (this.status) {
            case COMPLETED -> ShipmentBookingStatus.WAREHOUSED;
            case WAREHOUSED -> ShipmentBookingStatus.WAREHOUSING;
            case WAREHOUSING -> ShipmentBookingStatus.PENDING;
            default -> this.status;
        };
    }

    public boolean isPending() {
        return this.status.isPending();
    }

    public boolean isWarehousing() {
        return this.status.isWarehousing();
    }

    public boolean isWarehoused() {
        return this.status.isWarehoused();
    }

    public boolean isCompleted() {
        return this.status.isCompleted();
    }

    // 规则：退单 → CANCELLED，不清除关联的出运单链接
    public void cancel() {
        AssertionUtils.must(!this.status.isCompleted() && !this.status.isCancelled(), "已完成或已退单不可重复退单");
        this.status = ShipmentBookingStatus.CANCELLED;
    }

    // 规则：激活 → 回到 PENDING，关联的出运单自动重锁
    public void activate() {
        AssertionUtils.must(this.status.isCancelled(), "只有已退单可激活");
        this.status = ShipmentBookingStatus.PENDING;
    }

    public boolean canCancel() {
        return !this.status.isCompleted() && !this.status.isCancelled();
    }

    public boolean canActivate() {
        return this.status.isCancelled();
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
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
            this.status = ShipmentBookingStatus.PENDING;
        }
        if (this.feeAllocationMethod == null) {
            this.feeAllocationMethod = FeeAllocationMethod.VOLUME;
        }
    }
}