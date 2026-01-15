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
 * 工厂核料单条目
 */
@Entity
@Table(name = "factory_material_verify_slip_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialVerifySlipItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_material_verify_slip_id", nullable = false)
    private FactoryMaterialVerifySlip factoryMaterialVerifySlip;

    /**
     * 排产计划id
     */
    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId;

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

    /**
     * 物料
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    /**
     * 当前库存数量
     */
    @Column(name = "current_stock_qty")
    private Integer currentStockQty;

    /**
     * 生产使用数量
     */
    @Column(name = "production_use_qty")
    private Integer productionUseQty;

    /**
     * 余料数量
     */
    @Column(name = "remainder_qty")
    private Integer remainderQty;

    /**
     * 实际库存数量
     */
    @Column(name = "actual_stock_qty")
    private Integer actualStockQty;

    /**
     * 余料占比
     */
    @Column(name = "remainder_ratio")
    private Double remainderRatio;

}
