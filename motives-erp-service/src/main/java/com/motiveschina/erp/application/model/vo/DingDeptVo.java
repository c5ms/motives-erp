package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "钉钉部门信息")
public class DingDeptVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "部门名称")
    private String name;

    @Schema(description = "钉钉部门ID")
    private Long deptId;

    @Schema(description = "父部门ID")
    private Long parentId;
}