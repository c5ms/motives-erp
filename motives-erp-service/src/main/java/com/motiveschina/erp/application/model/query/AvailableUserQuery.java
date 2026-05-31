package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "可添加用户查询")
public class AvailableUserQuery {

    @NotNull(message = "部门ID不能为空")
    @Schema(description = "部门ID")
    private Long deptId;

    @Schema(description = "搜索关键词（姓名/工号/手机号）")
    private String keyword;
}