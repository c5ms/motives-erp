package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.clause.ClauseStatus;
import com.motiveschina.erp.domain.common.clause.ClauseType;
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
@Schema(description = "条款")
public class ClauseDto {
    @Schema(description = "ID")
    private Long id;

    @NotBlank(message = "名称不能为空")
    @Size(max = 200, message = "名称长度不能超过200个字符")
    @Schema(description = "名称")
    private String name;

    @NotNull(message = "类型不能为空")
    @Schema(description = "类型")
    private ClauseType type;

    @NotBlank(message = "内容不能为空")
    @Schema(description = "内容")
    private String content;

    @Schema(description = "状态")
    private ClauseStatus status;
}

