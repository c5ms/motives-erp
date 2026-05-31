package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.user.GroupType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "组简单信息")
public class GroupVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "组编号")
    private String deptCode;

    @Schema(description = "组名称")
    private String name;

    @Schema(description = "是否启用")
    private Boolean active;

    @Schema(description = "组类型")
    private GroupType type;
}