package com.motiveschina.erp.domain.bulk.material;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Table(name = "bulk_bom_group")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkBomGroup extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bom_id")
    private BulkBom bom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Type(value = JsonType.class)
    @Column(name = "skus", columnDefinition = "JSON")
    private List<BulkBomSku> skus = new ArrayList<>();

    @Column(name = "config_by_order")
    private boolean configByOrder;

    @Column(name = "config_by_color")
    private boolean configByColor;

    @Column(name = "config_by_size")
    private boolean configBySize;

    @Column(name = "is_consumption_separated")
    private boolean isConsumptionSeparated = false;

    @Column(name = "is_default")
    private boolean isDefault = false;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL)
    @OrderBy("sortNum")
    private List<BulkMaterial> materials = new ArrayList<>();

    public BulkMaterial createNewMaterial() {
        var material = new BulkMaterial();
        material.setGroup(this);
        material.setBom(bom);
        materials.add(material);
        return material;
    }

    public void update(List<BulkOrder> orders) {
        this.skus = summarySkus(orders);
        this.skus.sort(Comparator.comparing(BulkBomSku::getCode));
    }

    private List<BulkBomSku> summarySkus(List<BulkOrder> orders) {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
            .flatMap(order -> order.getItems().stream())
            .map(this::createSku)
            .filter(sku -> !sku.isEmpty())
            .collect(Collectors.groupingBy(
                BulkBomSku::getCode,
                Collectors.reducing(BulkBomSku::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    public BulkBomSku createSku(BulkOrderItem item) {
        var sku = new BulkBomSku();
        if (configByColor) {
            sku.setGarmentColor(item.getBulkOrder().getColor());
        }
        if (configBySize) {
            sku.setGarmentSize(item.getSize());
        }
        if (configByOrder) {
            sku.setPo(item.getBulkOrder().getPo());
        }
        sku.setTotalQuantity(item.getTotalQuantity());
        return sku;
    }

}
