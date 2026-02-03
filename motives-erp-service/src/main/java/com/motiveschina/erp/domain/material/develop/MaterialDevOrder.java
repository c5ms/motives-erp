package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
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
@Table(name = "material_dev_order")
@Getter
@Setter
@FieldNameConstants
@NamedEntityGraph(name = MaterialDevOrder.GRAPH_WITH_ITEMS, attributeNodes = {
    @NamedAttributeNode("items"),
    @NamedAttributeNode("customer")
})
public class MaterialDevOrder extends AbstractDomainRoot {

    public static final String GRAPH_WITH_ITEMS = "MaterialDevOrder.withItems";

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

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
    private MaterialDevOrderStatus status = MaterialDevOrderStatus.DRAFT;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialDevOrderItem> items = new ArrayList<>();

    public void tidy() {
        for (MaterialDevOrderItem item : this.items) {
            item.tidy();
        }
        this.amount = this.items.stream()
            .map(MaterialDevOrderItem::getSampleFeeApplyAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.quantity = this.items.stream()
            .map(MaterialDevOrderItem::getApplyQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public MaterialDevOrderItem createItem() {
        var item = new MaterialDevOrderItem();
        item.setOrder(this);
        item.setCurrency(this.currency);
        this.items.add(item);
        return item;
    }

    public Optional<MaterialDevOrderItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public List<MaterialDevOrderItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream()
            .map(this::findItem)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        this.items.removeAll(removed);
        return removed;
    }

    public boolean canDelete() {
        return status == MaterialDevOrderStatus.DRAFT;
    }

    public void submit() {
        this.status = MaterialDevOrderStatus.EFFECTIVE;
    }

    public void startProcess() {
        this.status = MaterialDevOrderStatus.DEVELOPING;
    }

    public void completeProcess() {
        this.status = MaterialDevOrderStatus.COMPLETED;
    }
}
