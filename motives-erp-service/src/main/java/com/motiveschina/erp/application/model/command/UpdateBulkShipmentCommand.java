package com.motiveschina.erp.application.model.command;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateBulkShipmentCommand {
    @NotNull
    private Long id;
    private BigDecimal totalGrossWeight;
    private BigDecimal totalNetWeight;
    private BigDecimal totalVolume;
    private Integer cartonQuantity;
    private String packing;
    private String brand;
    private String inlandOrigin;
    private String hsCode;
    private String remark;
    private BigDecimal tariffRate;
}