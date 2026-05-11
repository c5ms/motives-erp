package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "样衣入库单据保存命令")
public class SampleGarmentInboundCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "入库明细列表")
    private List<SampleGarmentInboundItemCommand> items;
}