package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.common.material.CategoryType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料查询条件")
public class MaterialQuery {

    @Schema(description = "类型")
    private CategoryType category;

    @Schema(description = "二级分类")
    private String subcategory;

    @Schema(description = "物料名称")
    private String name;

    @Schema(description = "状态")
    private BizDictStatus status;
}

