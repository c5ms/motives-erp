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
@Table(name = "factory_material_remain")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialRemain extends AbstractDomainRoot {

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
    @OneToMany(mappedBy = "factoryMaterialRemain", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FactoryMaterialRemainder> remainders = new ArrayList<>();

    @OneToMany(mappedBy = "factoryMaterialRemain", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FactoryMaterialRemainderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private FactoryMaterialRemainStatus status = FactoryMaterialRemainStatus.PENDING;

    public static FactoryMaterialRemain create(Factory factory, Customer customer, String styleNo) {
        var remain = new FactoryMaterialRemain();
        remain.factory = factory;
        remain.customer = customer;
        remain.styleNo = styleNo;
        return remain;
    }

    public FactoryMaterialRemain withRemark(String remark) {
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

    public FactoryMaterialRemainder addProductionSchedule(ProductionSchedule schedule) {
        var remainder = new FactoryMaterialRemainder();
        remainder.setFactoryMaterialRemain(this);
        remainder.setProductionSchedule(schedule);
        remainder.setBulkOrderId(schedule.getBulkOrderId());
        this.remainders.add(remainder);
        return remainder;
    }

    /**
     * 以出运明细为主添加核料排产（记录出运数量，用于按出运数量计算理论消耗）
     */
    public FactoryMaterialRemainder addProductionScheduleWithShipment(ProductionSchedule schedule, Long bulkShipmentItemId, Integer shipmentQty) {
        var remainder = new FactoryMaterialRemainder();
        remainder.setFactoryMaterialRemain(this);
        remainder.setProductionSchedule(schedule);
        remainder.setBulkOrderId(schedule.getBulkOrderId());
        remainder.setBulkShipmentItemId(bulkShipmentItemId);
        remainder.setShipmentQty(shipmentQty);
        this.remainders.add(remainder);
        return remainder;
    }

    public void resetItems(List<FactoryMaterialRemainderItem> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
            this.items.forEach(item -> item.setFactoryMaterialRemain(this));
        }
    }

    public void submit() {
        AssertionUtils.must(this.status == FactoryMaterialRemainStatus.PENDING || this.status == FactoryMaterialRemainStatus.REVOKED, "核料单状态无效");
        this.status = FactoryMaterialRemainStatus.COMPLETED;
    }

    public void revoke() {
        AssertionUtils.must(this.status == FactoryMaterialRemainStatus.COMPLETED, "核料单状态无效");
        this.status = FactoryMaterialRemainStatus.REVOKED;
    }

}
