package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "sales_order_material_size")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderMaterialSize extends AbstractDomainRoot {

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
     * 成衣尺码
     */
    @Column(name = "garment_size", length = 50)
    private String garmentSize;

    /**
     * 物料尺码
     */
    @Column(name = "material_size", length = 50)
    private String materialSize;

}
