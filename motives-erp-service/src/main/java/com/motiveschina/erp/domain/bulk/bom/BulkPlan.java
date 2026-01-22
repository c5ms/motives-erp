package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.bom.support.BulkPlanColorListConverter;
import com.motiveschina.erp.domain.bulk.bom.support.BulkPlanCustomerOrderNoListConverter;
import com.motiveschina.erp.domain.bulk.bom.support.BulkPlanSizeListConverter;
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

    @Column(name = "style_no",  length = 50)
    private String styleNo;

    @NotBlank
    @Column(name = "name",  length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",  length = 20)
    private BulkPlanStatus status = BulkPlanStatus.DRAFT;

    // todo 考虑是否删除plan的物料状态属性
    @Enumerated(EnumType.STRING)
    @Column(name = "material_plan_status",  length = 20)
    private BulkPlanMaterialStatus materialPlanStatus = BulkPlanMaterialStatus.PENDING;

    @Column(name = "remark")
    private String remark;

    @Convert(converter = BulkPlanSizeListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<BulkPlanSize> sizes = new ArrayList<>();

    @Convert(converter = BulkPlanColorListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<BulkPlanColor> colors = new ArrayList<>();

    @Convert(converter = BulkPlanCustomerOrderNoListConverter.class)
    @Column(name = "customer_order_nos", columnDefinition = "JSON")
    private List<BulkPlanCustomerOrderNo> customerOrderNos = new ArrayList<>();

    @JoinColumn(name = "bulk_plan_id")
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<BulkOrder> orders = new ArrayList<>();

    @OneToMany(mappedBy = "bulkPlan", cascade = CascadeType.ALL)
    private List<BulkBom> boms= new ArrayList<>();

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

    public void tidy() {
        this.colors = summaryColors();
        this.sizes = summarySizes();
        this.customerOrderNos = calculateCustomerOrderNos();

        // sort evert lists
        this.sizes.sort(Comparator.comparing(BulkPlanSize::getSize));
        this.colors.sort(Comparator.comparing(BulkPlanColor::getColor));
        this.customerOrderNos.sort(Comparator.comparing(BulkPlanCustomerOrderNo::getCustomerOrderNo));

        // update bom sku
        for (BulkBom bom : boms) {
            bom.update(orders);
        }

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

    public BulkBom createBom() {
        return createBom(false);
    }

    public BulkBom createBom(boolean isDefault) {
        var bom = new BulkBom();
        bom.setBulkPlan(this);
        bom.setCustomer(this.customer);
        bom.setStyleNo(this.styleNo);
        bom.setConfigByOrder(false);
        bom.setConfigByColor(false);
        bom.setConfigBySize(false);
        bom.setConsumptionSeparated(false);
        bom.setDefault(isDefault);
        this.boms.add(bom);
        return bom;
    }

    public void removeBom(BulkBom bom) {
        this.boms.removeIf(t->t.hasTheSameId( bom));
    }

}
