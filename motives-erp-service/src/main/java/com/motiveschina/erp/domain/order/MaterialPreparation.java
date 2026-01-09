package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "material_preparation")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialPreparation extends AbstractDomainRoot {
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<MaterialPreparationItem> items = new java.util.ArrayList<>();

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    @Column(name = "season", length = 50)
    private String season;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private MaterialCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialPreparationStatus status = MaterialPreparationStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 20)
    private MaterialPreparationPurpose purpose;

    @Column(name = "remark", length = 500)
    private String remark;

    public MaterialPreparationItem createNewItem() {
        var item = new MaterialPreparationItem();
        item.setOrder(this);
        items.add(item);
        return item;
    }

    public java.util.Optional<MaterialPreparationItem> findItem(Long id) {
        if (id == null) {
            return java.util.Optional.empty();
        }
        return items.stream()
            .filter(i -> java.util.Objects.equals(i.getId(), id))
            .findFirst();
    }

    public java.util.List<MaterialPreparationItem> removeItems(java.util.List<Long> itemIds) {
        var removed = itemIds.stream()
            .map(this::findItem)
            .filter(java.util.Optional::isPresent)
            .map(java.util.Optional::get)
            .toList();
        items.removeAll(removed);
        return removed;
    }

    public void submit() {
        com.motiveschina.erp.framework.utils.AssertionUtils.must(this.status == MaterialPreparationStatus.DRAFT, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "状态不可提交"));
        this.status = MaterialPreparationStatus.EFFECTIVE;
    }

    public void revoke() {
        com.motiveschina.erp.framework.utils.AssertionUtils.must(this.status == MaterialPreparationStatus.EFFECTIVE, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "状态不可撤销"));
        this.status = MaterialPreparationStatus.DRAFT;
    }
}
