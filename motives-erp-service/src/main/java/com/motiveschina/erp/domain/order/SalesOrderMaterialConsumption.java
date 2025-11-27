package com.motiveschina.erp.domain.order;


import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SalesOrderMaterialConsumption {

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
