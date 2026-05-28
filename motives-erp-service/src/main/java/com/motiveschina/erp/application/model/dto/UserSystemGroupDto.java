package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SystemGroupVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "用户系统内组织架构关联")
public class UserSystemGroupDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "系统内组织架构ID列表（批量授权）")
    private List<Long> systemGroupIds;

    @Schema(description = "系统内组织架构信息列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SystemGroupVo> systemGroups;

    @Schema(description = "有效起始日期")
    private LocalDate validFrom;

    @Schema(description = "有效结束日期")
    private LocalDate validTo;
}