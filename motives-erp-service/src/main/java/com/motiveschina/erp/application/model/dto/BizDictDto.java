package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "业务字典")
public class BizDictDto {
    @Schema(description = "ID")
    private Long id;

    @NotBlank(message = "字典编码不能为空")
    @Size(max = 100, message = "字典编码长度不能超过100个字符")
    @Schema(description = "字典编码")
    private String dictionary;

    @NotBlank(message = "业务字典项编码不能为空")
    @Size(max = 100, message = "业务字典项编码长度不能超过100个字符")
    @Schema(description = "业务字典项编码")
    private String code;

    @NotBlank(message = "业务字典项标签不能为空")
    @Size(max = 200, message = "业务字典项标签长度不能超过200个字符")
    @Schema(description = "业务字典项标签")
    private String label;

    @Size(max = 500, message = "业务字典项描述长度不能超过500个字符")
    @Schema(description = "业务字典项描述")
    private String description;

    @Schema(description = "业务字典项扩展字段")
    private Map<String, String> extension;

    @Schema(description = "状态")
    private BizDictStatus status;
}

