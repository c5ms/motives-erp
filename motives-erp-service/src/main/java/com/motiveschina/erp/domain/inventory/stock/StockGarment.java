package com.motiveschina.erp.domain.inventory.stock;

import com.motiveschina.erp.domain.core.model.SampleGarmentSource;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

/**
 * 样衣规格值对象
 * <p>
 * 存储样衣的颜色、尺码、类型、成分等规格信息
 * 作为嵌入式值对象嵌入 Stock 实体中
 * </p>
 */
@Getter
@Setter
@Embeddable
public class StockGarment {

    @Column(name = "garment_color", length = 50)
    private String color;

    @Column(name = "garment_size", length = 20)
    private String size;

    @Enumerated(EnumType.STRING)
    @Column(name = "sample_garment_source", length = 20)
    private SampleGarmentSource sampleGarmentSource;

    @Column(name = "garment_composition", length = 200)
    private String composition;
}
