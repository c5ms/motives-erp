package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "sales_order_fabric")
@Getter
@Setter
public class SalesOrderFabric extends AbstractDomainRoot {

    /**
     * 面料名称
     */
    //todo 是手写还是通过物料采购清单带过来的？此时下bom不考虑价格把？
     //todo 下面料时 密度是否需要填写？三方系统没有，但是Fabric里面有
    @Column(name = "name")
    private String name;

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
     * 采购类型 (采购、客供、预下、工厂采购)
     */
    //todo 辅料里新贝没有 预下为什么？
    @Column(name = "purchase_type", length = 50)
    private String purchaseType;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 下单状态
     */
    //todo 下单状态考虑可以不要了，用采购状态代替？
    @Column(name = "order_status", length = 50)
    private String orderStatus;

    /**
     * 采购状态
     */
    //todo 考虑状态流有哪些？
    @Column(name = "purchase_status", length = 50)
    private String purchaseStatus;

    /**
     * 单件用量
     */
    //todo 衣橱参数  新贝在辅料有用量
    @Column(name = "unit_consumption", precision = 5, scale = 2)
    private BigDecimal unitConsumption;

    /**
     * 损耗(%)
     */
    @Column(name = "loss_rate", precision = 5, scale = 2)
    private BigDecimal lossRate;

    /**
     * 供应商ID
     */
    //todo 下bom订单时,是否要先带入供应商？，还是后续匹配
    @Column(name = "supplier_id")
    private String SupplierId;

    //todo 面料有分色、分码、通用概念，是平铺还是列表展示? 待商讨***
    //todo 订单物料的 面料、辅料属性很类似，是否考虑 一个表？还是分表？
}
