package com.motiveschina.erp.domain.order;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SalesOrderMaterialSize extends AbstractDomainRoot {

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
