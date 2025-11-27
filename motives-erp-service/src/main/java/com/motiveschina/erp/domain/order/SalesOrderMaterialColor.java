package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "sales_order_material_color")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderMaterialColor extends AbstractDomainRoot {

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
     * 成衣颜色
     */
    @Column (name = "garment_color", length = 50)
    private String garmentColor;

    /**
     * 物料颜色
     */
    @Column (name = "material_color", length = 50)
    private String materialColor;

}
