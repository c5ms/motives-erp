package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkBomStatus status = BulkBomStatus.DRAFT;

    @Column(name = "remark")
    private String remark;

    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "completed_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal completedQty = BigDecimal.ZERO;

    @Column(name = "mrp_dirty")
    private Boolean mrpDirty = Boolean.TRUE;

    @Column(name = "mrp_calculated_at")
    private LocalDateTime mrpCalculatedAt;

    @Type(JsonType.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<BulkBomSize> sizes = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<BulkBomColor> colors = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "pos", columnDefinition = "JSON")
    private List<BulkBomPo> pos = new ArrayList<>();

    @OneToMany(mappedBy = "bom", cascade = CascadeType.ALL)
    private List<BulkBomGroup> groups = new ArrayList<>();

    @OneToMany
    @JoinTable(name = "bulk_bom_image",
        joinColumns = @JoinColumn(name = "bulk_bom_id", referencedColumnName = "id"),
        inverseJoinColumns = @JoinColumn(name = "sys_file_id", referencedColumnName = "id")
    )
    @OrderColumn(name = "sort_order")
    private List<SysFile> images = new ArrayList<>();

    public void submit() {
        this.status = BulkBomStatus.EFFECTIVE;
    }

    public boolean isEffective() {
        return this.status == BulkBomStatus.EFFECTIVE;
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

    public void update(List<BulkOrder> orders) {
        var safeOrders = orders != null ? orders : Collections.<BulkOrder>emptyList();

        this.colors = summaryColors(safeOrders);
        this.sizes = summarySizes(safeOrders);
        this.pos = calculatePo(safeOrders);

        // sort every lists
        this.sizes.sort(Comparator.comparing(BulkBomSize::getSize));
        this.colors.sort(Comparator.comparing(BulkBomColor::getColor));
        this.pos.sort(Comparator.comparing(BulkBomPo::getPo));

        // update bom sku
        for (BulkBomGroup bom : groups) {
            bom.update(safeOrders);
        }
    }

    private List<BulkBomColor> summaryColors(List<BulkOrder> orders) {
        if (orders == null || orders.isEmpty()) {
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
                        Collectors.reducing(BulkBomColor::merge)))
                .values()
                .stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    private BulkBomColor createColor(BulkOrderItem item) {
        var color = new BulkBomColor();
        color.setColor(item.getColor());
        color.setQuantity(item.getTotalQuantity());
        return color;
    }

    private List<BulkBomSize> summarySizes(List<BulkOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(this::createSize)
                .filter(size -> size.getSize() != null && !size.getSize().isEmpty())
                .collect(Collectors.groupingBy(
                        BulkBomSize::getSize,
                        Collectors.reducing(BulkBomSize::merge)))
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

    private List<BulkBomPo> calculatePo(List<BulkOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
                .map(this::summaryOrders)
                .filter(no -> no.getPo() != null && !no.getPo().isEmpty())
                .collect(Collectors.groupingBy(
                        BulkBomPo::getPo,
                        Collectors.reducing(BulkBomPo::merge)))
                .values()
                .stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    private BulkBomPo summaryOrders(BulkOrder order) {
        var po = new BulkBomPo();
        po.setPo(order.getPo());
        po.setQuantity(order.getTotalOrderQuantity() != null ? order.getTotalOrderQuantity() : 0);
        return po;
    }

    public BulkBomGroup createGroup() {
        return createGroup(false);
    }

    public BulkBomGroup createGroup(boolean isDefault) {
        var bom = new BulkBomGroup();
        bom.setBom(this);
        bom.setCustomer(this.customer);
        bom.setConfigByOrder(false);
        bom.setConfigByColor(false);
        bom.setConfigBySize(false);
        bom.setDefault(isDefault);
        this.groups.add(bom);
        return bom;
    }

}
