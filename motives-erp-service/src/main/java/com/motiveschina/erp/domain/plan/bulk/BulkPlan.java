package com.motiveschina.erp.domain.plan.bulk;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.order.BulkOrder;
import com.motiveschina.erp.domain.order.BulkOrderBudgetStatus;
import com.motiveschina.erp.domain.order.BulkOrderItem;
import com.motiveschina.erp.domain.order.BulkPlanStatus;
import com.motiveschina.erp.domain.plan.bulk.support.BulkPlanColorListConverter;
import com.motiveschina.erp.domain.plan.bulk.support.BulkPlanCustomerOrderNoListConverter;
import com.motiveschina.erp.domain.plan.bulk.support.BulkPlanSizeListConverter;
import com.motiveschina.erp.domain.plan.bulk.support.BulkPlanSkuListConverter;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.*;
import java.util.stream.Collectors;

@Table(name = "bulk_plan")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkPlan extends AbstractDomainRoot {

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    @NotBlank
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BulkPlanStatus status = BulkPlanStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status", nullable = false, length = 20)
    private BulkPlanBudgetStatus budgetStatus = BulkPlanBudgetStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_plan_status", nullable = false, length = 20)
    private BulkPlanMaterialStatus materialPlanStatus = BulkPlanMaterialStatus.PENDING;

    @Column(name = "remark")
    private String remark;

    @Convert(converter = BulkPlanSkuListConverter.class)
    @Column(name = "skus", columnDefinition = "JSON")
    private List<BulkPlanSku> skus = new ArrayList<>();

    @Column(name = "config_by_order")
    private boolean configByOrder;

    @Column(name = "config_by_color")
    private boolean configByColor;

    @Column(name = "config_by_size")
    private boolean configBySize;

    /**
     * 分用量
     */
    @Column(name = "is_consumption_separated")
    private boolean isConsumptionSeparated = false;

    @Convert(converter = BulkPlanSizeListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<BulkPlanSize> sizes = new ArrayList<>();

    @Convert(converter = BulkPlanColorListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<BulkPlanColor> colors = new ArrayList<>();

    @Convert(converter = BulkPlanCustomerOrderNoListConverter.class)
    @Column(name = "customer_order_nos", columnDefinition = "JSON")
    private List<BulkPlanCustomerOrderNo> customerOrderNos = new ArrayList<>();

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL)
    @OrderBy("sortNum")
    private List<BulkMaterial> materials = new ArrayList<>();

    @JoinColumn(name = "bulk_plan_id")
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<BulkOrder> orders = new ArrayList<>();

    public void submit() {
        this.status = BulkPlanStatus.EFFECTIVE;
    }

    public void close() {
        this.status = BulkPlanStatus.CLOSED;
    }

    public void reopen() {
        this.status = BulkPlanStatus.EFFECTIVE;
    }

    public void submitMaterials() {
        this.materialPlanStatus = BulkPlanMaterialStatus.SUBMITTED;
    }

    public void pendingMaterialsSubmission() {
        this.materialPlanStatus = BulkPlanMaterialStatus.PENDING;
    }

    public void tidyBudgetStatus() {
        var allBudgetCompleted = this.getOrders().stream().allMatch(BulkOrder::isBudgetCompleted);
        var hasBudgetDraft = this.getOrders().stream().anyMatch(order ->
            order.getBudgetStatus() != null &&
            order.getBudgetStatus() == BulkOrderBudgetStatus.DRAFT
        );
        if (allBudgetCompleted) {
            this.budgetStatus = BulkPlanBudgetStatus.COMPLETED;
        } else if (hasBudgetDraft) {
            this.budgetStatus = BulkPlanBudgetStatus.ONGOING;
        } else {
            this.budgetStatus = BulkPlanBudgetStatus.PENDING;
        }
    }

    public Optional<BulkMaterial> findMaterial(Long materialId) {
        return materials.stream()
            .filter(m -> m.hasTheSameId(materialId))
            .findFirst();
    }

    public BulkMaterial createNewMaterial() {
        var material = new BulkMaterial();
        material.setPlan(this);
        materials.add(material);
        return material;
    }

    public void boundOrders(List<BulkOrder> orders) {
        for (BulkOrder addedOrder : orders) {
            if (Objects.isNull(addedOrder.getBulkPlanId())) {
                this.orders.add(addedOrder);
            }
        }
    }

    public void unboundOrder(Long orderId) {
        orders.removeIf(order -> Objects.equals(order.getId(), orderId));
    }

    public Optional<BulkOrder> findBoundOrder(Long bulkOrderId) {
        return orders.stream()
            .filter(order -> Objects.equals(order.getId(), bulkOrderId))
            .findFirst();
    }

    public boolean isEffective() {
        return this.status == BulkPlanStatus.EFFECTIVE;
    }

    public void submitBudgets() {
        for (BulkOrder order : this.getOrders()) {
            if (!order.isBudgetCompleted()) {
                order.submitBudget();
            }
        }
        this.tidyBudgetStatus();
    }

    public void tidy() {
        this.colors = summaryColors();
        this.sizes = summarySizes();
        this.skus = summarySkus();
        this.customerOrderNos = calculateCustomerOrderNos();

        // sort evert lists
        this.skus.sort(Comparator.comparing(BulkPlanSku::getCode));
        this.sizes.sort(Comparator.comparing(BulkPlanSize::getSize));
        this.colors.sort(Comparator.comparing(BulkPlanColor::getColor));
        this.customerOrderNos.sort(Comparator.comparing(BulkPlanCustomerOrderNo::getCustomerOrderNo));
    }

    private List<BulkPlanColor> summaryColors() {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        var colors = orders.stream()
            .flatMap(order -> order.getItems().stream())
            .map(this::createColor)
            .filter(color -> color.getColor() != null && !color.getColor().isEmpty())
            .toList();

        return colors.stream()
            .collect(Collectors.groupingBy(
                BulkPlanColor::getColor,
                Collectors.reducing(BulkPlanColor::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private BulkPlanColor createColor(BulkOrderItem item) {
        var color = new BulkPlanColor();
        color.setColor(item.getColorCode() != null ? item.getColorCode() : item.getColor());
        color.setQuantity(item.getTotalQuantity());
        return color;
    }

    private List<BulkPlanSize> summarySizes() {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
            .flatMap(order -> order.getItems().stream())
            .map(this::createSize)
            .filter(size -> size.getSize() != null && !size.getSize().isEmpty())
            .collect(Collectors.groupingBy(
                BulkPlanSize::getSize,
                Collectors.reducing(BulkPlanSize::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private BulkPlanSize createSize(BulkOrderItem item) {
        var size = new BulkPlanSize();
        size.setSize(item.getSize());
        size.setQuantity(item.getTotalQuantity());
        return size;
    }

    private List<BulkPlanCustomerOrderNo> calculateCustomerOrderNos() {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
            .map(this::summaryOrders)
            .filter(no -> no.getCustomerOrderNo() != null && !no.getCustomerOrderNo().isEmpty())
            .collect(Collectors.groupingBy(
                BulkPlanCustomerOrderNo::getCustomerOrderNo,
                Collectors.reducing(BulkPlanCustomerOrderNo::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private BulkPlanCustomerOrderNo summaryOrders(BulkOrder order) {
        var customerOrderNo = new BulkPlanCustomerOrderNo();
        customerOrderNo.setCustomerOrderNo(order.getCustomerOrderNo());
        customerOrderNo.setQuantity(order.getTotalQuantity() != null ? order.getTotalQuantity() : 0);
        return customerOrderNo;
    }

    private List<BulkPlanSku> summarySkus() {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
            .flatMap(order -> order.getItems().stream())
            .map(this::createSku)
            .filter(sku -> !sku.isEmpty())
            .collect(Collectors.groupingBy(
                BulkPlanSku::getCode,
                Collectors.reducing(BulkPlanSku::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    public BulkPlanSku createSku(BulkOrderItem item) {
        var sku = new BulkPlanSku();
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
