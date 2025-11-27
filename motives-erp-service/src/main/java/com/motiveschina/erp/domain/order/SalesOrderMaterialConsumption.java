package com.motiveschina.erp.domain.order;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "sales_order_material_consumption")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderMaterialConsumption {

    /**
     * 订单主信息ID
     */
    @Column(name = "sales_order_id", nullable = false)
    private String salesOrderId;

    /**
     * 物料信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_material_id",nullable = false,referencedColumnName = "id")
    private SalesOrderMaterial salesOrderMaterial;

    /**
     * 成衣用量
     */
    @Column(name = "garment_consumption", length = 50)
    private String garmentConsumption;

    /**
     * 物料用量
     */
    @Column(name = "material_consumption", length = 50)
    private String materialConsumption;
}
