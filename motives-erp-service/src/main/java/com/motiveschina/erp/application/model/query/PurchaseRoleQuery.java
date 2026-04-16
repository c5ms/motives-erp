package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购角色查询条件")
public class PurchaseRoleQuery {
    @Schema(description = "角色编码")
    private String code;

    @Schema(description = "角色名称模糊")
    private String name;
}
