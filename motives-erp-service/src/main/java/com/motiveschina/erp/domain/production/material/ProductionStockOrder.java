package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "production_stock_order")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionStockOrder extends AbstractDomainRoot {

    /**
     * 工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 款号
     */
    @Column(name = "style_no", length = 50)
    private String styleNo;

    /**
     * 备注
     */
    @Column(name = "remark", length = 200)
    private String remark;

    /**
     * 大货出运单
     */
    @Column(name = "bulk_shipment_id")
    private Long bulkShipmentId;
    /**
     * 核料单子项(待核料的排产项)
     */
    @OneToMany(mappedBy = "productionStockOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionStockOrderRemainder> remainders = new ArrayList<>();

    @OneToMany(mappedBy = "productionStockOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionStockOrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ProductionStockOrderStatus status = ProductionStockOrderStatus.PENDING;

    public static ProductionStockOrder create(Factory factory, Customer customer, String styleNo) {
        var order = new ProductionStockOrder();
        order.factory = factory;
        order.customer = customer;
        order.styleNo = styleNo;
        return order;
    }

    public ProductionStockOrder withRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public void withBulkShipmentId(Long bulkShipmentId) {
        this.bulkShipmentId = bulkShipmentId;
    }

    public boolean hasProductionSchedule(Long productionScheduleId) {
        if (productionScheduleId == null || CollectionUtils.isEmpty(this.remainders)) {
            return false;
        }
        return this.remainders.stream().anyMatch(r -> Objects.equals(r.getProductionSchedule().getId(), productionScheduleId));
    }

    public ProductionStockOrderRemainder addProductionSchedule(ProductionSchedule schedule) {
        var remainder = new ProductionStockOrderRemainder();
        remainder.setProductionStockOrder(this);
        remainder.setProductionSchedule(schedule);
        remainder.setBulkOrderId(schedule.getBulkOrderId());
        this.remainders.add(remainder);
        return remainder;
    }

    public ProductionStockOrderRemainder addProductionScheduleWithShipment(ProductionSchedule schedule, Long bulkShipmentItemId, Integer shipmentQty) {
        var remainder = new ProductionStockOrderRemainder();
        remainder.setProductionStockOrder(this);
        remainder.setProductionSchedule(schedule);
        remainder.setBulkOrderId(schedule.getBulkOrderId());
        remainder.setBulkShipmentItemId(bulkShipmentItemId);
        remainder.setShipmentQty(shipmentQty);
        this.remainders.add(remainder);
        return remainder;
    }

    public void resetItems(List<ProductionStockOrderItem> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
            this.items.forEach(item -> item.setProductionStockOrder(this));
        }
    }

    public void submit() {
        AssertionUtils.must(this.status == ProductionStockOrderStatus.PENDING || this.status == ProductionStockOrderStatus.REVOKED, "核料单状态无效");
        this.status = ProductionStockOrderStatus.COMPLETED;
    }

    public void revoke() {
        AssertionUtils.must(this.status == ProductionStockOrderStatus.COMPLETED, "核料单状态无效");
        this.status = ProductionStockOrderStatus.REVOKED;
    }

}
