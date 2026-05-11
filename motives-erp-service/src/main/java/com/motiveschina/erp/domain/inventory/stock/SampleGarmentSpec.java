package com.motiveschina.erp.domain.inventory.stock;

import com.motiveschina.erp.domain.inventory.sample.SampleGarmentType;
import jakarta.persistence.*;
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
public class SampleGarmentSpec {

    @Column(name = "sample_color", length = 50)
    private String color;

    @Column(name = "sample_size", length = 20)
    private String size;

    @Enumerated(EnumType.STRING)
    @Column(name = "sample_garment_type", length = 20)
    private SampleGarmentType sampleGarmentType;

    @Column(name = "sample_composition", length = 200)
    private String composition;
}