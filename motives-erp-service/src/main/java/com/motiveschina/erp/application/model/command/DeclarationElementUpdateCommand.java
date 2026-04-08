package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.declaration.element.DeclarationElementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "申报要素更新命令")
public class DeclarationElementUpdateCommand {

    @NotNull(message = "报关商品ID不能为空")
    @Schema(description = "报关商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long cusDeclareGoodId;

    @Schema(description = "HS编码")
    private String hsCode;

    @Schema(description = "报关品名")
    private String declarationName;

    @Schema(description = "申报要素")
    private String declarationElement;

    @Schema(description = "成份/原料/组份")
    private String stuff;

    @Schema(description = "货物规格")
    private String goodsSpec;

    @Schema(description = "货物型号")
    private String goodsModel;

    @Schema(description = "货物品牌")
    private String goodsBrand;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "境内货源地")
    private String domesticSource;

    @NotNull(message = "类型不能为空")
    @Schema(description = "类型（BULK/MATERIAL）", requiredMode = Schema.RequiredMode.REQUIRED)
    private DeclarationElementType type;

    @Schema(description = "款式ID（大货类型时必填）")
    private Long styleId;

    @Schema(description = "物料ID（物料类型时必填）")
    private Long materialId;
}
