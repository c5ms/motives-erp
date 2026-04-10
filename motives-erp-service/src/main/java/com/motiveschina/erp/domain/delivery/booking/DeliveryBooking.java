package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.FeeAllocationMethod;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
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
import java.util.Objects;

@Table(name = "delivery_booking")
@Entity
@Getter
@Setter
@FieldNameConstants
public class DeliveryBooking extends AbstractDomainRoot {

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

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 买方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Company buyer;

    // 卖方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sellers_id")
    private Company sellers;


    @Column(name = "currency", length = 20)
    private String currency;

    //todo 预算费用的总计
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    @Column(name = "total_boxes")
    private Integer totalCarton;

    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    @Column(name = "total_value", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalValue;

    // 集装箱数量
    @Column(name = "total_container_quantity")
    private Integer totalContainerQuantity;

    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    @OneToMany(mappedBy = "deliveryBooking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryBookingFee> fees = new ArrayList<>();

    @OneToMany(mappedBy = "deliveryBooking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryBookingFile> files = new ArrayList<>();

    // 费用分摊方式
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_allocation_method", length = 30)
    private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private DeliveryBookingStatus status = DeliveryBookingStatus.DRAFT;

    @Column(name = "booked_at")
    private LocalDate bookedAt;
    @Column(name = "booking_no", length = 100)
    private String bookingNo;
    @Column(name = "booking_remark", length = 500)
    private String bookingRemark;

    @Column(name = "cargo_ready_at")
    private LocalDate cargoReadyAt;
    @Column(name = "cargo_ready_remark", length = 500)
    private String cargoReadyRemark;

    @Column(name = "shipped_at")
    private LocalDate shippedAt;
    @Column(name = "shipped_remark", length = 500)
    private String shippedRemark;

    @Column(name = "delivered_at")
    private LocalDate deliveredAt;

    @Column(name = "delivered_remark", length = 500)
    private String deliveredRemark;

    public void updateFromRequests(Collection<DeliveryRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            this.totalGrossWeight = BigDecimal.ZERO;
            this.totalNetWeight = BigDecimal.ZERO;
            this.totalCarton = 0;
            this.totalVolume = BigDecimal.ZERO;
            this.totalValue = BigDecimal.ZERO;
            this.totalContainerQuantity = 0;
            this.invoiceNos = new ArrayList<>();
            return;
        }
        this.totalGrossWeight = requests.stream()
            .map(DeliveryRequest::getTotalGrossWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalNetWeight = requests.stream()
            .map(DeliveryRequest::getTotalNetWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalCarton = requests.stream()
            .map(DeliveryRequest::getTotalCarton)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.totalVolume = requests.stream()
            .map(DeliveryRequest::getTotalVolume)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalValue = requests.stream()
            .map(DeliveryRequest::getTotalValue)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalContainerQuantity = requests.stream()
            .map(DeliveryRequest::getContainerQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.invoiceNos = requests.stream()
            .map(DeliveryRequest::getInvoiceNos)
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .distinct()
            .sorted()
            .toList();
    }

    public BigDecimal getTotalExpectedFeeAmount() {
        return this.fees.stream()
            .map(DeliveryBookingFee::getExpectedAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
