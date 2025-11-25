package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "sales_order_material_color_size_qty")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderMaterialColorSizeQty extends AbstractDomainRoot {

    /**
     * 订单主信息ID
     */
    @Column (name = "sales_order_id", nullable = false)
    private String salesOrderId;

    /**
     * 物料信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_material_id",nullable = false,referencedColumnName = "id")
    private SalesOrderMaterial salesOrderMaterial;

    /**
     * 色码用量分类
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 50)
    private SalesOrderMaterialColorSizeType type;

    /**
     * 名称
     */
    private String name;

    /**
     * 含义值
     */
    private String value;


}
