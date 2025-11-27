package com.motiveschina.erp.domain.order;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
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
     * 主订单ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id", nullable = false,referencedColumnName = "id")
    private SalesOrder salesOrder;

    /**
     * 类型 面料、辅料
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private MaterialCategory category;

    /**
     * 部位
     */
    @Column(name = "part")
    private String part;

    /**
     * 二级分类
     */
    @Column(name = "subcategory", nullable = false)
    private String subcategory;

    /**
     * 物料名称
     */
    @Column(name = "material_id")
    private String materialId;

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
    @Column(name = "width", precision = 5, scale = 2)
    private BigDecimal width;

    /**
     * 克重g/m²
     */
    @Column(name = "gram_weight", precision = 5, scale = 2)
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
    private SalesOrderAcquireType acquireType;

    /**
     * po订单号(指定某一个物料仅此po使用，其他po不使用)
     */
    @Column(name = "order_no", length = 50)
    private String orderNo;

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
     * 下单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", length = 50)
    private SalesOrderMaterialStatus orderStatus;


    /**
     * 采购进展
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_status", length = 50)
    private SalesOrderPurchaseStatus purchaseStatus;

    /**
     * 提交锁定状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "is_submitted", length = 50)
    private MaterialSubmitStatus isSubmitted = MaterialSubmitStatus.NOT_SUBMITTED;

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
    @Column(name = "sort")
    private Integer sort;

    /**
     * 物料分色明细
     */
    @OneToMany(mappedBy = "salesOrderMaterial")
    private List<SalesOrderMaterialColor> salesOrderMaterialColors = Lists.newArrayList();

    /**
     * 物料分码明细
     */
    @OneToMany(mappedBy = "salesOrderMaterial")
    private List<SalesOrderMaterialSize> salesOrderMaterialSizes = Lists.newArrayList();

    /**
     * 物料分码分量明细
     */
    @OneToMany(mappedBy = "salesOrderMaterial")
    private List<SalesOrderMaterialConsumption> consumptions = Lists.newArrayList();


}
