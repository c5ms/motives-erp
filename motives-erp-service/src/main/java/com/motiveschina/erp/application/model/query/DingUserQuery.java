package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户查询")
public class DingUserQuery {
    private Long deptId;
    private String name;
    private String jobNumber;
    private Boolean active;
    private Long positionId;
}
