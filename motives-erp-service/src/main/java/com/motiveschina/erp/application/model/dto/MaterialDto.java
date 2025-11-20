package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.material.MaterialStatus;
import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料")
public class MaterialDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotNull(message = "类型不能为空")
    @Schema(description = "类型")
    private MaterialCategory category;

    @NotBlank(message = "二级分类不能为空")
    @Size(max = 100, message = "二级分类长度不能超过100个字符")
    @Schema(description = "二级分类")
    private String subcategory;

    @Size(max = 200, message = "物料名称长度不能超过200个字符")
    @Schema(description = "物料名称")
    private String name;

    @Size(max = 50, message = "单位长度不能超过50个字符")
    @Schema(description = "单位")
    private String unit;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private MaterialStatus status;
}

