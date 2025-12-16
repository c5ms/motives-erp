package com.motiveschina.erp.domain.plan.material;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter(AccessLevel.PROTECTED)
@EqualsAndHashCode
public class MaterialConfig {

    @Column(name = "material_color")
    private String materialColor;

    @Column(name = "material_size")
    private String materialSize;

    @Column(name = "material_loss_rate")
    private BigDecimal materialLossRate;

    @Column(name = "material_consumption")
    private BigDecimal materialConsumption;

    public static MaterialConfig of(String materialColor, String materialSize, BigDecimal materialLossRate, BigDecimal materialConsumption) {
        var config = new MaterialConfig();
        config.materialColor = materialColor;
        config.materialSize = materialSize;
        config.materialLossRate = materialLossRate;
        config.materialConsumption = materialConsumption;
        return config;
    }

}
