package com.motiveschina.erp.domain.material.order;

import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHead;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Table(name = "material_purchase_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialPurchaseOrderStatus status = MaterialPurchaseOrderStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialPurchaseOrderPurpose purpose;

    @Column(name = "remark", length = 500)
    private String remark;

    // 计划排产工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_factory_id")
    private Factory planFactory;

    // 计划加贸手册
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_eml_head_id")
    private SasNptsEmlHead planEmlHead;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseOrderItem> items = new ArrayList<>();

    public MaterialPurchaseOrderItem createNewItem() {
        var item = new MaterialPurchaseOrderItem();
        item.setOrder(this);
        items.add(item);
        return item;
    }

    public Optional<MaterialPurchaseOrderItem> findItem(Long id) {
        if (id == null) return Optional.empty();
        return items.stream().filter(i -> i.hasTheSameId(id)).findFirst();
    }

    public List<MaterialPurchaseOrderItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream().map(this::findItem).filter(Optional::isPresent).map(Optional::get).toList();
        items.removeAll(removed);
        return removed;
    }

    public void submit() {
        this.status = MaterialPurchaseOrderStatus.EFFECTIVE;
    }

    public void revoke() {
        this.status = MaterialPurchaseOrderStatus.DRAFT;
    }
}
