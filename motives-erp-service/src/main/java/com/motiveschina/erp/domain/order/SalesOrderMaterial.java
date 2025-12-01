package com.motiveschina.erp.domain.order;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialColorListConverter;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialConsumptionListConverter;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialSizeListConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "sales_order_material")
@Getter
@Setter
public class SalesOrderMaterial extends AbstractDomainRoot {

    /**
     * 类型 面料、辅料
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private MaterialCategory category;

    /**
     * 订单执行计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "execution_id", nullable = false)
    private SalesOrderExecution execution;

    /**
     * 部位
     */
    @Column(name = "part")
    private String part;

    /**
     * 物料名称
     */
    @Column(name = "material_id")
    private Long materialId;

    /**
     * 物料分类
     */
    @Column(name = "subcategory", nullable = false)
    private String subcategory;

    /**
     * 规格说明
     */
    @Column(name = "specification", length = 200)
    private String specification;

    /**
     * 成分
     */
    @Column(name = "composition", length = 100)
    private String composition;

    /**
     * 幅宽(m)
     */
    @Column(name = "width")
    private String width;

    /**
     * 克重g/m²
     */
    @Column(name = "gram_weight")
    private BigDecimal gramWeight;

    /**
     * 单位
     */
    @Column(name = "unit", length = 20)
    private String unit;

    /**
     * 采购类型 (采购、客供、工厂采购)
     */
    @Column(name = "purchase_type", length = 50)
    private SalesOrderMaterialAcquireType acquireType;

    /**
     * po订单号(指定某一个物料仅此订单使用)
     */
    @Column(name = "order_id")
    private Long orderId;

    /**
     * 预算单价  -预留字段
     */
    @Column(name = "budget_price", precision = 5, scale = 2)
    private BigDecimal budgetPrice;

    /**
     * 是否超预算 -预留字段
     */
    @Column(name = "is_over_budget")
    private Boolean isOverBudget;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;


    /**
     * 采购进展
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "progress", length = 50)
    private SalesOrderMaterialProgress progress;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private SalesOrderMaterialStatus status = SalesOrderMaterialStatus.DRAFT;

    /**
     * 用量（如果是分用量,此值无效）
     */
    @Column(name = "consumption", precision = 5, scale = 2)
    private BigDecimal consumption;

    /**
     * 是否分色
     */
    @Column(name = "is_color_separated")
    private Boolean isColorSeparated;

    /**
     * 是否分码
     */
    @Column(name = "is_size_separated")
    private Boolean isSizeSeparated;

    /**
     * 是否分用量
     */
    @Column(name = "is_consumption_separated")
    private Boolean isConsumptionSeparated;

    /**
     * 损耗(%)
     */
    @Column(name = "loss_rate", precision = 5, scale = 2)
    private BigDecimal lossRate;

    /**
     * 需求数量和(统计物料需求总数)
     */
    @Column(name = "demand_qty", precision = 5, scale = 2)
    private BigDecimal demandQty;

    /**
     * 排序
     */
    @Column(name = "sort_num")
    private Integer sortNum;

    /**
     * 统配颜色
     */
    @Column(name = "color", length = 50)
    private String color;

    /**
     * 统配尺码
     */
    @Column(name = "size", length = 50)
    private String size;

    /**
     * 物料分色明细
     */
    @Convert(converter = SalesOrderMaterialColorListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<SalesOrderMaterialColor> colors = Lists.newArrayList();

    /**
     * 物料分码明细
     */
    @Convert(converter = SalesOrderMaterialSizeListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<SalesOrderMaterialSize> sizes = Lists.newArrayList();

    /**
     * 物料分码分量明细
     */
    @Convert(converter = SalesOrderMaterialConsumptionListConverter.class)
    @Column(name = "consumptions", columnDefinition = "JSON")
    private List<SalesOrderMaterialConsumption> consumptions = Lists.newArrayList();


}
