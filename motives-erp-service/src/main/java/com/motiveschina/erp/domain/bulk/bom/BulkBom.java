package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.domain.bulk.bom.support.BulkPlanSkuListConverter;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Table(name = "bulk_plan")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkBom  extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private BulkPlan bulkPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "style_no",  length = 50)
    private String styleNo;

    @Convert(converter = BulkPlanSkuListConverter.class)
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

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL)
    @OrderBy("sortNum")
    private List<BulkMaterial> materials = new ArrayList<>();


    public Optional<BulkMaterial> findMaterial(Long materialId) {
        return materials.stream()
            .filter(m -> m.hasTheSameId(materialId))
            .findFirst();
    }

    public BulkMaterial createNewMaterial() {
        var material = new BulkMaterial();
        material.setBom(this);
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
            sku.setGarmentColor(item.getColorCode() != null ? item.getColorCode() : item.getColor());
        }
        if (configBySize) {
            sku.setGarmentSize(item.getSize());
        }
        if (configByOrder) {
            sku.setCustomerOrderNo(item.getBulkOrder().getCustomerOrderNo());
        }
        sku.setTotalQuantity(item.getTotalQuantity());
        return sku;
    }

}
