package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料开发需求")
public class MaterialDevRequirementDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料名称（必填）", required = true)
    private String materialName;

    @Schema(description = "服装款式")
    private String garmentStyle;

    @Schema(description = "使用部位")
    private String usePart;

    @Schema(description = "服装厂国家和地区")
    private String factoryCountryRegion;

    @Schema(description = "品质要求")
    private String qualityRequirement;

    @Schema(description = "价格要求")
    private String priceRequirement;

    @Schema(description = "颜色要求")
    private String colorRequirement;

    @Schema(description = "数量要求")
    private BigDecimal quantityRequirement;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "交期要求")
    private String deliveryRequirement;

    @Schema(description = "检测要求")
    private String inspectionRequirement;

    @Schema(description = "成衣后处理")
    private String garmentPostProcess;

    @Schema(description = "其他要求")
    private String otherRequirement;
}
