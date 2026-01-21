package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "更新核料单物料实际库存（物料汇总录入）")
public class UpdateFactoryMaterialRemainMaterialActualCommand {

    @NotNull
    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "实际库存基本单位数量")
    private BigDecimal actualBaseUnitQty;

    @Schema(description = "实际库存采购单位数量")
    private BigDecimal actualPurchaseUnitQty;

    @Schema(description = "业务情况说明")
    private String businessDescription;

    @Schema(description = "工厂情况说明")
    private String factoryDescription;
}

