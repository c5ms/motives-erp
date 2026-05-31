package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "组信息")
public class GroupInfoVo {

    @Schema(description = "组编号")
    private String deptCode;

    @Schema(description = "组名称")
    private String name;
}