package com.motiveschina.erp.domain.material.prepare;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Table(name = "material_prep_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialPrepOrder extends AbstractDomainRoot {

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no",  length = 50)
    private String styleNo;

    @Column(name = "season", length = 50)
    private String season;

    @Enumerated(EnumType.STRING)
    @Column(name = "category",  length = 20)
    private MaterialCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",  length = 20)
    private MaterialPrepOrderStatus status = MaterialPrepOrderStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose",  length = 20)
    private MaterialPrepOrderPurpose purpose;

    @Column(name = "remark", length = 500)
    private String remark;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPrepOrderItem> items = new ArrayList<>();

    public MaterialPrepOrderItem createNewItem() {
        var item = new MaterialPrepOrderItem();
        item.setOrder(this);
        items.add(item);
        return item;
    }

    public Optional<MaterialPrepOrderItem> findItem(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return items.stream()
            .filter(i -> i.hasTheSameId(id))
            .findFirst();
    }

    public List<MaterialPrepOrderItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream()
            .map(this::findItem)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        items.removeAll(removed);
        return removed;
    }

    public void submit() {
        this.status = MaterialPrepOrderStatus.EFFECTIVE;
    }

    public void revoke() {
        this.status = MaterialPrepOrderStatus.DRAFT;
    }
}
