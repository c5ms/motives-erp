package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "部门信息")
public class DeptInfoVo {

    @Schema(description = "部门编号")
    private String deptCode;

    @Schema(description = "部门名称")
    private String name;
}