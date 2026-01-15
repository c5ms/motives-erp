package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialNature;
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
@Schema(description = "物料分类")
public class MaterialTypeDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "父分类ID")
    private Long parentId;

    @NotNull(message = "物料类型不能为空")
    @Schema(description = "物料类型")
    private MaterialCategory category;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 200, message = "分类名称长度不能超过200个字符")
    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "性质")
    private MaterialNature nature;

    @Size(max = 500, message = "描述长度不能超过500个字符")
    @Schema(description = "描述")
    private String description;

    @Schema(description = "编码", accessMode = Schema.AccessMode.READ_ONLY)
    private String code;

    @Schema(description = "路径", accessMode = Schema.AccessMode.READ_ONLY)
    private String path;
}
