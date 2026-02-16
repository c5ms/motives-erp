package com.motiveschina.erp.domain.sample.order;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "sample_order")
@Getter
@Setter
@FieldNameConstants
@NamedEntityGraph(name = SampleOrder.GRAPH_WITH_ITEMS, attributeNodes = {
    @NamedAttributeNode("items"),
    @NamedAttributeNode("customer")
})
public class SampleOrder extends AbstractDomainRoot {

    public static final String GRAPH_WITH_ITEMS = "SampleOrder.withItems";

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no", length = 50)
    private String styleNo;

    @Column(name = "style_description", length = 500)
    private String styleDescription;

    @Column(name = "season", length = 50)
    private String season;

    @Column(name = "product_name", length = 100)
    private String productName;

    @Column(name = "image", length = 500)
    private String image;

    @Column(name = "round_no", length = 20)
    private String roundNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "sample_type", length = 30)
    private SampleType sampleType;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", length = 20)
    private SampleOrderResult result = SampleOrderResult.PENDING;

    @Column(name = "is_charge")
    private Boolean isCharge = true;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "total_quantity")
    private Integer totalQuantity;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30)
    private SampleOrderStatus status = SampleOrderStatus.DRAFT;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "sample_completed_at")
    private LocalDateTime sampleCompletedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "feedback_remark", length = 2000)
    private String feedbackRemark;

    @Column(name = "source_order_id")
    private Long sourceOrderId;

    @OneToMany(mappedBy = "sampleOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SampleOrderItem> items = new ArrayList<>();

    public void tidy() {
        this.totalQuantity = items.stream()
            .map(SampleOrderItem::getQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.totalAmount = items.stream()
            .filter(i -> Boolean.TRUE.equals(i.getIsCharge()))
            .map(i -> Optional.ofNullable(i.getChargeUnitPrice()).orElse(BigDecimal.ZERO)
                .multiply(BigDecimal.valueOf(Optional.ofNullable(i.getQuantity()).orElse(0))))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Optional<SampleOrderItem> findItem(Long itemId) {
        if (itemId == null) return Optional.empty();
        return items.stream().filter(i -> Objects.equals(i.getId(), itemId)).findFirst();
    }

    public SampleOrderItem createItem() {
        var item = new SampleOrderItem();
        item.setSampleOrder(this);
        items.add(item);
        return item;
    }

    public List<SampleOrderItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream().map(this::findItem).filter(Optional::isPresent).map(Optional::get).toList();
        items.removeAll(removed);
        tidy();
        return removed;
    }
}
