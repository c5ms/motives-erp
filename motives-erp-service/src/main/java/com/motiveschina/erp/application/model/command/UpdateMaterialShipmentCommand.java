package com.motiveschina.erp.application.model.command;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateMaterialShipmentCommand {
    @NotNull
    private Long id;
    private Integer itemNo;
    private BigDecimal exportQuantity;
    private String brand;
    private String inlandOrigin;
    private String hsCode;
    private BigDecimal totalGrossWeight;
    private BigDecimal totalNetWeight;
    private BigDecimal totalVolume;
    private Integer totalPackages;
    private String packagingMethod;
    private Boolean isSupplierSelfDeclaration;
}
