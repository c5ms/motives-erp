package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 工厂收料单条目
 */
@Entity
@Table(name = "factory_material_receive_slip_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialReceiveSlipItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_material_receive_slip_id", nullable = false)
    private FactoryMaterialReceiveSlip factoryMaterialReceiveSlip;

    /**
     * 物料
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    /**
     * 物料数量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 0;

    /**
     * 大货订单
     */
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    /**
     * 大货物料
     */
    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

}
