package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.shared.enums.InventoryLocationType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.ObjectUtils;

@Getter
@Setter
@Embeddable
public class InventoryLocation implements ToSku {

    @Column(name = "loc_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryLocationType type;

    // 所在工厂
    @Column(name = "loc_factory_id")
    private Long factoryId;

    // 所在部门
    @Column(name = "loc_department_id")
    private Long departmentId;

    // 所在仓库
    @Column(name = "loc_warehouse_id")
    private Long warehouseId;

    // 供应商id，采购订单上的供应商
    @Column(name = "loc_supplier_id")
    private Long supplierId;

    protected InventoryLocation() {

    }

    public InventoryLocation(InventoryLocationType type, Long factoryId, Long departmentId, Long warehouseId, Long supplierId) {
        this.type = type;
        this.factoryId = factoryId;
        this.departmentId = departmentId;
        this.warehouseId = warehouseId;
        this.supplierId = supplierId;
    }

    public static InventoryLocation factory(long factoryId) {
        return new InventoryLocation(InventoryLocationType.FACTORY, factoryId, null, null, null);
    }

    public static InventoryLocation warehouse(long warehouseId) {
        return new InventoryLocation(InventoryLocationType.WAREHOUSE, null, null, warehouseId, null);
    }

    public static InventoryLocation department(long departmentId) {
        return new InventoryLocation(InventoryLocationType.DEPARTMENT, null, departmentId, null, null);
    }

    public static InventoryLocation supplier(long supplierId) {
        return new InventoryLocation(InventoryLocationType.SUPPLIER, null, null, null, supplierId);
    }

    public String toSku() {
        return String.format("%s#%s", type, ObjectUtils.firstNonNull(factoryId, departmentId, warehouseId, supplierId));
    }

}
