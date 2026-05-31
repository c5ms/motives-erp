package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.GroupVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "用户组关联")
public class UserDeptDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "组ID列表（批量授权）")
    private List<Long> groupIds;

    @Schema(description = "组信息列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<GroupVo> groups;
}