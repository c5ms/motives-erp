package com.motiveschina.erp.domain.material.sample;

import com.motiveschina.erp.domain.sys.material.MaterialCategory;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "material_sample_order")
@Getter
@Setter
@FieldNameConstants
@NamedEntityGraph(name = MaterialSampleOrder.GRAPH_WITH_ITEMS, attributeNodes = {
    @NamedAttributeNode("items"),
    @NamedAttributeNode("customer")
})
public class MaterialSampleOrder extends AbstractDomainRoot {

    public static final String GRAPH_WITH_ITEMS = "MaterialSampleOrder.withItems";

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @Column(name = "apply_category", length = 50)
    private String applyCategory;

    @Column(name = "style_no", length = 100)
    private String styleNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "customer_designated_material")
    private Boolean customerDesignatedMaterial;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @Column(name = "currency", length = 50)
    private String currency;

    @Column(name = "business_remark", length = 1000)
    private String businessRemark;

    @Column(name = "dev_remark", length = 1000)
    private String devRemark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialSampleOrderStatus status = MaterialSampleOrderStatus.DRAFT;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialSampleOrderItem> items = new ArrayList<>();

    public void tidy() {
        for (MaterialSampleOrderItem item : this.items) {
            item.tidy();
        }
        this.amount = this.items.stream()
            .map(MaterialSampleOrderItem::getSampleFeeApplyAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.quantity = this.items.stream()
            .map(MaterialSampleOrderItem::getApplyQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public MaterialSampleOrderItem createItem() {
        var item = new MaterialSampleOrderItem();
        item.setOrder(this);
        item.setCurrency(this.currency);
        this.items.add(item);
        return item;
    }

    public Optional<MaterialSampleOrderItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public List<MaterialSampleOrderItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream()
            .map(this::findItem)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        this.items.removeAll(removed);
        return removed;
    }

    public boolean canDelete() {
        return status == MaterialSampleOrderStatus.DRAFT;
    }

    public void submit() {
        this.status = MaterialSampleOrderStatus.PENDING;
    }

    public void startProcess() {
        this.status = MaterialSampleOrderStatus.ONGOING;
    }

    public void completeProcess() {
        this.status = MaterialSampleOrderStatus.COMPLETED;
    }
}
