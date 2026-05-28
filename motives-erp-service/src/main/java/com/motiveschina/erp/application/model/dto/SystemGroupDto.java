package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.DingDeptVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "系统内组织架构")
public class SystemGroupDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "组织架构编号不能为空")
    @Schema(description = "组织架构编号")
    private String code;

    @NotBlank(message = "组织架构名称不能为空")
    @Schema(description = "组织架构名称")
    private String name;

    @NotNull(message = "部门不能为空")
    @Schema(description = "对应的钉钉部门ID（一对一）")
    private Long deptId;

    @Schema(description = "部门信息", accessMode = Schema.AccessMode.READ_ONLY)
    private DingDeptVo dept;

    @Schema(description = "创建人ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long createdBy;

    @Schema(description = "是否自动创建", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean autoCreated;

    @Schema(description = "是否启用")
    private Boolean active;
}