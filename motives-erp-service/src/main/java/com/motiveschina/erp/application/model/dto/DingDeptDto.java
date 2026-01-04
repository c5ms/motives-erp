package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "部门")
public class DingDeptDto implements Serializable {

    @Schema(description = "部门ID")
    private Long deptId;

    @Schema(description = "父级部门id")
    private Long parentId;

    @Schema(description = "部门名称")
    private String name;

}
