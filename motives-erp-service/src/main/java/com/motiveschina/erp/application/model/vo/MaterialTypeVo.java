package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialNature;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料分类简单信息")
public class MaterialTypeVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "父分类ID")
    private Long parentId;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "性质")
    private MaterialNature nature;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "路径")
    private String path;
}

