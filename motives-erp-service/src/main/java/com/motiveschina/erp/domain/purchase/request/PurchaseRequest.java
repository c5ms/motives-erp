package com.motiveschina.erp.domain.purchase.request;

import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead;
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

@Table(name = "purchase_request")
@Entity
@Getter
@Setter
@FieldNameConstants
public class PurchaseRequest extends AbstractDomainRoot {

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
    private PurchaseRequestStatus status = PurchaseRequestStatus.DRAFT;

    @Column(name = "remark", length = 500)
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_factory_id")
    private Factory planFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_eml_head_id")
    private SasNptsEmlHead planEmlHead;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseRequestItem> items = new ArrayList<>();

    public PurchaseRequestItem createNewItem() {
        var item = new PurchaseRequestItem();
        item.setRequest(this);
        items.add(item);
        return item;
    }

    public Optional<PurchaseRequestItem> findItem(Long id) {
        if (id == null) return Optional.empty();
        return items.stream().filter(i -> i.hasTheSameId(id)).findFirst();
    }

    public List<PurchaseRequestItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream().map(this::findItem).filter(Optional::isPresent).map(Optional::get).toList();
        items.removeAll(removed);
        return removed;
    }

}
