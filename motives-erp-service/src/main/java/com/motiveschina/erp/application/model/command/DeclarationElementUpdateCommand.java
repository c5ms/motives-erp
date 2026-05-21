package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.GoodType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeclarationElementUpdateCommand {
    @NotNull
    private Long cusDeclareGoodId;
    private String hsCode;
    private String declarationName;
    private String declarationElement;
    private String stuff;
    private String goodsSpec;
    private String goodsModel;
    private String goodsBrand;
    private String unit;
    private String domesticSource;
    @NotNull
    private GoodType type;
    private Long styleId;
    private Long materialId;
}
