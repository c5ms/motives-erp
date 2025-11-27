package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SalesOrderMaterialColor extends AbstractDomainRoot {

    /**
     * 成衣颜色
     */
    @Column(name = "garment_color", length = 50)
    private String garmentColor;

    /**
     * 物料颜色
     */
    @Column(name = "material_color", length = 50)
    private String materialColor;

}
