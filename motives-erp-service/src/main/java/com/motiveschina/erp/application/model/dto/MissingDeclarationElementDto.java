package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.GoodType;
import lombok.Data;

@Data
public class MissingDeclarationElementDto {
    private GoodType type;
    private Long entityId;
    private String entityCode;
    private String entityName;
    private String hsCode;
    private String gdsModelDesc;
    private String customsUnit;
    private String domesticSource;
    private java.time.LocalDateTime customsAt;
}
