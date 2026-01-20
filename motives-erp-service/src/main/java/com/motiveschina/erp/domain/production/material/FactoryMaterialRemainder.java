package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "factory_material_remainder")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialRemainder extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_material_remain_id", nullable = false)
    private FactoryMaterialRemain factoryMaterialRemain;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id", nullable = false)
    private ProductionSchedule productionSchedule;

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FactoryMaterialRemainderStatus status = FactoryMaterialRemainderStatus.PENDING;

    public void complete() {
        this.status = FactoryMaterialRemainderStatus.COMPLETED;
    }

}
