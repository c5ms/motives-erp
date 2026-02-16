package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Table(name = "bulk_bom")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkBom extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no", length = 50)
    private String styleNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkBomStatus status = BulkBomStatus.DRAFT;

    @Column(name = "remark")
    private String remark;

    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "completed_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal completedQty = BigDecimal.ZERO;

    @Type(JsonType.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<BulkBomSize> sizes = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<BulkBomColor> colors = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "customer_order_nos", columnDefinition = "JSON")
    private List<BulkBomCustomerOrderNo> customerOrderNos = new ArrayList<>();

    @JoinColumn(name = "bom_id")
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<BulkOrder> orders = new ArrayList<>();

    @OneToMany(mappedBy = "bom", cascade = CascadeType.ALL)
    private List<BulkBomGroup> groups = new ArrayList<>();

    public void submit() {
        this.status = BulkBomStatus.EFFECTIVE;
    }

    public void close() {
        this.status = BulkBomStatus.CLOSED;
    }

    public void reopen() {
        this.status = BulkBomStatus.EFFECTIVE;
    }

    public void boundOrders(List<BulkOrder> orders) {
        for (BulkOrder addedOrder : orders) {
            if (Objects.isNull(addedOrder.getBomId())) {
                this.orders.add(addedOrder);
            }
        }
    }

    public void unboundOrder(Long orderId) {
        orders.removeIf(order -> Objects.equals(order.getId(), orderId));
    }

    public boolean isEffective() {
        return this.status == BulkBomStatus.EFFECTIVE;
    }

    public void tidy() {
        this.colors = summaryColors();
        this.sizes = summarySizes();
        this.customerOrderNos = calculatePo();

        // sort evert lists
        this.sizes.sort(Comparator.comparing(BulkBomSize::getSize));
        this.colors.sort(Comparator.comparing(BulkBomColor::getColor));
        this.customerOrderNos.sort(Comparator.comparing(BulkBomCustomerOrderNo::getCustomerOrderNo));

        // update bom sku
        for (BulkBomGroup bom : groups) {
            bom.update(orders);
        }
    }

    private List<BulkBomColor> summaryColors() {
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
                BulkBomColor::getColor,
                Collectors.reducing(BulkBomColor::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private BulkBomColor createColor(BulkOrderItem item) {
        var color = new BulkBomColor();
        color.setColor(item.getBulkOrder().getColor());
        color.setQuantity(item.getTotalQuantity());
        return color;
    }

    private List<BulkBomSize> summarySizes() {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
            .flatMap(order -> order.getItems().stream())
            .map(this::createSize)
            .filter(size -> size.getSize() != null && !size.getSize().isEmpty())
            .collect(Collectors.groupingBy(
                BulkBomSize::getSize,
                Collectors.reducing(BulkBomSize::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private BulkBomSize createSize(BulkOrderItem item) {
        var size = new BulkBomSize();
        size.setSize(item.getSize());
        size.setQuantity(item.getTotalQuantity());
        return size;
    }

    private List<BulkBomCustomerOrderNo> calculatePo() {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
            .map(this::summaryOrders)
            .filter(no -> no.getCustomerOrderNo() != null && !no.getCustomerOrderNo().isEmpty())
            .collect(Collectors.groupingBy(
                BulkBomCustomerOrderNo::getCustomerOrderNo,
                Collectors.reducing(BulkBomCustomerOrderNo::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private BulkBomCustomerOrderNo summaryOrders(BulkOrder order) {
        var po = new BulkBomCustomerOrderNo();
        po.setCustomerOrderNo(order.getCustomerOrderNo());
        po.setQuantity(order.getTotalQuantity() != null ? order.getTotalQuantity() : 0);
        return po;
    }

    public BulkBomGroup createBom() {
        return createBom(false);
    }

    public BulkBomGroup createBom(boolean isDefault) {
        var bom = new BulkBomGroup();
        bom.setBom(this);
        bom.setCustomer(this.customer);
        bom.setStyleNo(this.styleNo);
        bom.setConfigByOrder(false);
        bom.setConfigByColor(false);
        bom.setConfigBySize(false);
        bom.setConsumptionSeparated(false);
        bom.setDefault(isDefault);
        this.groups.add(bom);
        return bom;
    }

}
