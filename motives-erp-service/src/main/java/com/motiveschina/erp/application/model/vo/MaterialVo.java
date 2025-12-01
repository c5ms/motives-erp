package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料简单信息")
public class MaterialVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料名称")
    private String name;

    @Schema(description = "二级分类")
    private String subcategory;

    @Schema(description = "单位")
    private String unit;
}

