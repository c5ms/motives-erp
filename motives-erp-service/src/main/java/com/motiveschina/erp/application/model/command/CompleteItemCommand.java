package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "样衣入库明细办结命令")
public class CompleteItemCommand {

    @Schema(description = "明细ID")
    private Long itemId;

    @Schema(description = "存放位置说明")
    private String locationRemark;
}