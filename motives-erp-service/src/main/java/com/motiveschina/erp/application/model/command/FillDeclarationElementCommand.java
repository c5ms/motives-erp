package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.GoodType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FillDeclarationElementCommand {
    @NotNull
    private GoodType type;
    @NotNull
    private Long entityId;
    private String hsCode;
    private String gdsModelDesc;
    private String customsUnit;
    private String domesticSource;
}
