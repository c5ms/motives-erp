package com.motiveschina.erp.application.model.command;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateMaterialCustomsCommand {
    @NotNull
    private Long materialId;
    private String hsCode;
    private String gdsModelDesc;
    private String customsUnit;
}
