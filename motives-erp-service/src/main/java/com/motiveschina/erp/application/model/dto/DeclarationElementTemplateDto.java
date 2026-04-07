package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.declaration.element.DeclarationElementType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "申报要素模板")
public class DeclarationElementTemplateDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本")
    private Long version;

    @Schema(description = "类型")
    private DeclarationElementType type;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式")
    private StyleVo style;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料")
    private MaterialVo material;

    @Schema(description = "HS编码")
    private String hsCode;

    @Schema(description = "报关品名")
    private String declarationName;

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

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;
}
