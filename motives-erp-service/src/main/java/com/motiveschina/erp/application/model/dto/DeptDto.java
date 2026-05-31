package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.DingDeptVo;
import com.motiveschina.erp.domain.sys.user.DeptType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "部门")
public class DeptDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "部门编号不能为空")
    @Schema(description = "部门编号")
    private String deptCode;

    @NotBlank(message = "部门名称不能为空")
    @Schema(description = "部门名称")
    private String name;

    @NotNull(message = "钉钉部门不能为空")
    @Schema(description = "对应的钉钉部门ID（一对一）")
    private Long dingDeptId;

    @Schema(description = "钉钉部门信息", accessMode = Schema.AccessMode.READ_ONLY)
    private DingDeptVo dingDept;

    @Schema(description = "创建人ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long createdBy;

    @Schema(description = "是否启用")
    private Boolean active;

    @Schema(description = "部门类型")
    private DeptType type;
}