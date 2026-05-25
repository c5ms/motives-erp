package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.GoodType;
import lombok.Data;

@Data
public class DeclarationElementDto {
    private GoodType type;
    private Long styleId;
    private Long materialId;
    private String hsCode;
    private String declarationName;
    private String declarationElement;
    private String stuff;
    private String goodsSpec;
    private String goodsModel;
    private String goodsBrand;
    private String unit;
    private String domesticSource;
}
