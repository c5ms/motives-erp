package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "delivery_schedule")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class DeliverySchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private DeliveryPlan plan;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrier_id", nullable = false)
    private Supplier carrier;

    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryScheduleItem> items = new ArrayList<>();

    @Column(name = "shipping_date")
    private LocalDate shippingDate;

    @Column(name = "estimated_arrival_date")
    private LocalDate estimatedArrivalDate;

    @Column(name = "freight_unit_price", precision = 18, scale = 8)
    private BigDecimal freightUnitPrice;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "contract_id")
    private Long contractId;

    @Column(name = "contract_no", length = 50)
    private String contractNo;

    @Column(name = "contracted", nullable = false)
    private Boolean contracted = false;

    @Column(name = "shipping_method", length = 50)
    private String shippingMethod;

    @Column(name = "tracking_no", length = 100)
    private String trackingNo;

    public static DeliverySchedule create(DeliveryPlan plan, Supplier carrier) {
        var schedule = new DeliverySchedule();
        schedule.plan = plan;
        schedule.salesOrderId = plan.getSalesOrderId();
        schedule.carrier = carrier;
        schedule.setItems(new ArrayList<>());
        return schedule;
    }

    public DeliverySchedule setItems(List<DeliveryScheduleItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setSchedule(this));
        this.tidy();
        return this;
    }

    public Optional<DeliveryScheduleItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public DeliveryScheduleItem createNewItem() {
        var item = new DeliveryScheduleItem();
        item.setSchedule(this);
        this.items.add(item);
        return item;
    }

    public DeliverySchedule withPlan(DeliveryPlan plan) {
        this.plan = plan;
        this.salesOrderId = plan.getSalesOrderId();
        return this;
    }

    public DeliverySchedule withCarrier(Supplier carrier) {
        this.carrier = carrier;
        return this;
    }

    public DeliverySchedule withTimeLimitation(LocalDate shippingDate, LocalDate estimatedArrivalDate) {
        this.shippingDate = shippingDate;
        this.estimatedArrivalDate = estimatedArrivalDate;
        return this;
    }

    public DeliverySchedule withFreightPrice(BigDecimal freightUnitPrice, String currency) {
        this.freightUnitPrice = freightUnitPrice;
        this.currency = currency;
        this.tidy();
        return this;
    }

    public DeliverySchedule withShippingMethod(String shippingMethod) {
        this.shippingMethod = shippingMethod;
        return this;
    }

    public DeliverySchedule withTrackingNo(String trackingNo) {
        this.trackingNo = trackingNo;
        return this;
    }

    public void signContract(Long contractId, String contractNo) {
        this.contractId = contractId;
        this.contractNo = contractNo;
        this.contracted = true;
    }

    public void releaseContract() {
        this.contractId = null;
        this.contractNo = null;
        this.contracted = false;
    }

    private void tidy() {
        this.quantity = this.items.stream()
            .map(DeliveryScheduleItem::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var itemTotalAmount = this.items.stream()
            .filter(item -> item.getFreightUnitPrice() != null && item.getQuantity() != null)
            .map(item -> item.getFreightUnitPrice().multiply(item.getQuantity()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (itemTotalAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.totalAmount = itemTotalAmount.setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
            return;
        }

        if (this.freightUnitPrice == null || this.quantity.compareTo(BigDecimal.ZERO) == 0) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }

        this.totalAmount = this.freightUnitPrice.multiply(this.quantity)
            .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
    }

}

