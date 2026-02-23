package com.motiveschina.erp.domain.develop.order;

import com.motiveschina.erp.domain.develop.delivery.SampleOrderDelivery;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "sample_order")
@Getter
@Setter
@FieldNameConstants
public class SampleOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "remark", length = 2000)
    private String remark;

    @Column(name = "round_no", length = 50)
    private String roundNo;

    // 客户要求
    @Column(name = "requirement", length = 2000)
    private String requirement;

    @Column(name = "charge_currency", length = 20)
    private String chargeCurrency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SampleOrderStatus status = SampleOrderStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", length = 20)
    private SampleOrderResult result = SampleOrderResult.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private SampleOrderType type = SampleOrderType.INITIAL;

    @Column(name = "total_charge_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalChargeAmount = BigDecimal.ZERO;

    @Column(name = "total_quantity")
    private Integer totalQuantity = 0;

    @Column(name = "received_quantity")
    private Integer receivedQuantity = 0;

    @Column(name = "delivered_quantity")
    private Integer deliveredQuantity = 0;

    @Column(name = "produced_quantity")
    private Integer producedQuantity = 0;

    @OrderBy("id")
    @OneToMany(mappedBy = "sampleOrder", cascade = ALL, orphanRemoval = true)
    private List<SampleOrderItem> items = new ArrayList<>();

    @OrderBy("id")
    @OneToMany(mappedBy = "sampleOrder", cascade = ALL, orphanRemoval = true)
    private List<SampleOrderCharge> charges = new ArrayList<>();

    @OrderBy("id")
    @OneToMany(mappedBy = "sampleOrder", cascade = ALL, orphanRemoval = true)
    private List<SampleOrderDelivery> deliveries = new ArrayList<>();

    @OrderBy("id")
    @OneToMany(mappedBy = "sampleOrder", cascade = ALL, orphanRemoval = true)
    private List<SampleOrderReceipt> receipts = new ArrayList<>();

    public Optional<SampleOrderItem> findItem(Long itemId) {
        return items.stream().filter(item -> item.hasTheSameId(itemId)).findFirst();
    }

    public List<SampleOrderItem> removeItems(List<Long> itemIds) {
        var removed = items.stream().filter(item -> itemIds.contains(item.getId())).collect(Collectors.toList());
        items.removeAll(removed);
        return removed;
    }

    public SampleOrderItem createItem() {
        var item = new SampleOrderItem();
        item.setSampleOrder(this);
        items.add(item);
        return item;
    }

    public Optional<SampleOrderCharge> findCharge(Long chargeId) {
        return charges.stream().filter(item -> item.hasTheSameId(chargeId)).findFirst();
    }

    public List<SampleOrderCharge> removeCharges(Collection<Long> chargeIds) {
        var removed = charges.stream()
            .filter(charge -> chargeIds.contains(charge.getId()))
            .collect(Collectors.toList());
        charges.removeAll(removed);
        return removed;
    }

    public SampleOrderCharge createCharge() {
        var charge = new SampleOrderCharge();
        charge.setSampleOrder(this);
        charges.add(charge);
        return charge;
    }

    public void submit() {
        this.status = SampleOrderStatus.ONGOING;
    }

    public void complete() {
        AssertionUtils.must(this.status != SampleOrderStatus.CANCELED, "已取消的打样单不能完成");
        this.status = SampleOrderStatus.COMPLETED;
    }

    public SampleOrderDelivery createDelivery() {
        var delivery = new SampleOrderDelivery();
        delivery.setSampleOrder(this);
        deliveries.add(delivery);
        return delivery;
    }

    public SampleOrderReceipt createReceipt() {
        var receipt = new SampleOrderReceipt();
        receipt.setSampleOrder(this);
        receipts.add(receipt);
        return receipt;
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        this.totalQuantity = items.stream()
            .map(SampleOrderItem::getQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.totalChargeAmount = charges.stream()
            .map(SampleOrderCharge::getAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        this.receivedQuantity = receipts.stream()
            .map(SampleOrderReceipt::getQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.deliveredQuantity = deliveries.stream()
            .map(SampleOrderDelivery::getQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
    }

}
