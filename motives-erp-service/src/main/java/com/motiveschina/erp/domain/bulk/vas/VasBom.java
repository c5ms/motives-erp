package com.motiveschina.erp.domain.bulk.vas;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "vas_bom")
@Getter
@Setter
@FieldNameConstants
public class VasBom extends AbstractDomainRoot {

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
    @Column(name = "status", length = 20)
    private VasBomStatus status = VasBomStatus.DRAFT;

    @Column(name = "remark")
    private String remark;

    @Column(name = "config_by_order")
    private boolean configByOrder;

    @Column(name = "config_by_color")
    private boolean configByColor;

    @Column(name = "config_by_size")
    private boolean configBySize;

    @Column(name = "mrp_dirty")
    private Boolean mrpDirty = Boolean.TRUE;

    @Column(name = "mrp_calculated_at")
    private LocalDateTime mrpCalculatedAt;

    @Type(JsonType.class)
    @Column(name = "skus", columnDefinition = "JSON")
    private List<VasBomSku> skus = new ArrayList<>();

    @OneToMany(mappedBy = "vasBom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VasBomItem> items = new ArrayList<>();

    public void updateSkus(List<BulkOrder> orders) {
        this.skus = summarySkus(orders != null ? orders : Collections.emptyList());
        this.skus.sort(Comparator.comparing(VasBomSku::getCode));
    }

    private List<VasBomSku> summarySkus(List<BulkOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
            .flatMap(order -> order.getItems().stream())
            .map(this::createSku)
            .filter(sku -> !sku.isEmpty())
            .collect(Collectors.groupingBy(
                VasBomSku::getCode,
                Collectors.reducing(VasBomSku::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private VasBomSku createSku(BulkOrderItem item) {
        var sku = new VasBomSku();
        if (configByColor) {
            sku.setGarmentColor(item.getColor());
        }
        if (configBySize) {
            sku.setGarmentSize(item.getSize());
        }
        if (configByOrder) {
            var order = item.getBulkOrder();
            sku.setPo(order != null ? order.getPo() : null);
        }
        sku.setTotalQuantity(item.getTotalQuantity());
        sku.addBulkOrderItemId(item.getId());
        return sku;
    }

    public void submit() {
        this.status = VasBomStatus.EFFECTIVE;
    }

    public boolean isEffective() {
        return this.status == VasBomStatus.EFFECTIVE;
    }

    public boolean isMrpDirty() {
        return Boolean.TRUE.equals(this.mrpDirty);
    }

    public void markMrpDirty() {
        this.mrpDirty = Boolean.TRUE;
        this.mrpCalculatedAt = null;
    }

    public void markMrpCalculated() {
        this.mrpDirty = Boolean.FALSE;
        this.mrpCalculatedAt = LocalDateTime.now();
    }

    public Optional<VasBomItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst();
    }

    public VasBomItem createItem() {
        var item = new VasBomItem();
        item.setVasBom(this);
        this.items.add(item);
        return item;
    }

    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.hasTheSameId(itemId));
    }

    public boolean canModifyConfig() {
        return this.items.isEmpty();
    }

    public void removeInvalidSkuItems(Set<String> validSkuCodes) {
        var purchasedIds = this.items.stream()
            .filter(i -> !validSkuCodes.contains(i.getSkuCode()))
            .filter(i -> Boolean.TRUE.equals(i.getIsPurchased()))
            .map(VasBomItem::getId)
            .toList();
        
        if (!purchasedIds.isEmpty()) {
            throw new IllegalStateException("存在已采购物料行关联到已移除SKU: " + purchasedIds);
        }
        this.items.removeIf(i -> !validSkuCodes.contains(i.getSkuCode()));
    }
}