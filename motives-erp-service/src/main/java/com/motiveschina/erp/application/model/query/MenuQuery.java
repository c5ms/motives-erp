package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sys.menu.MenuStatus;
import com.motiveschina.erp.domain.sys.menu.MenuType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "菜单查询条件")
public class MenuQuery {

    @Schema(description = "菜单名称模糊")
    private String name;

    @Schema(description = "菜单类型")
    private MenuType type;

    @Schema(description = "菜单状态")
    private MenuStatus status;
}