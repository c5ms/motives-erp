package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.user.DeptType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "部门简单信息")
public class DeptVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "部门编号")
    private String deptCode;

    @Schema(description = "部门名称")
    private String name;

    @Schema(description = "是否启用")
    private Boolean active;

    @Schema(description = "部门类型")
    private DeptType type;
}