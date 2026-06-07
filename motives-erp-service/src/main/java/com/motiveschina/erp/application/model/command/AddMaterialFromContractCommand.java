package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "从采购合同添加物料出货命令")
public class AddMaterialFromContractCommand {

    @NotNull(message = "出运单ID不能为空")
    @Schema(description = "出运单ID")
    private Long bulkShipmentOrderId;

    @Valid
    @NotEmpty(message = "物料列表不能为空")
    @Schema(description = "物料列表")
    private List<MaterialItem> items = new ArrayList<>();

    @Data
    @Schema(description = "物料项")
    public static class MaterialItem {

        @NotNull(message = "采购计划ID不能为空")
        @Schema(description = "采购计划ID")
        private Long purchaseScheduleId;

        @NotNull(message = "出货数量不能为空")
        @DecimalMin(value = "0.01", message = "出货数量必须大于0")
        @Schema(description = "出货数量")
        private BigDecimal exportQuantity;

        @Schema(description = "总毛重")
        private BigDecimal totalGrossWeight;

        @Schema(description = "总净重")
        private BigDecimal totalNetWeight;

        @Schema(description = "总体积")
        private BigDecimal totalVolume;

        @Schema(description = "总件数")
        private Integer totalPackages;

        @Schema(description = "包装方式")
        private String packagingMethod;
    }
}
