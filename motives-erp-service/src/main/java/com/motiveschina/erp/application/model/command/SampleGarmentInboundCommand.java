package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.SampleGarmentSource;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "样衣入库单据保存命令")
public class SampleGarmentInboundCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @NotNull(message = "来源不能为空")
    @Schema(description = "来源", requiredMode = Schema.RequiredMode.REQUIRED)
    private SampleGarmentSource source;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "备注")
    private String remark;

    @NotNull(message = "入库明细不能为空")
    @Size(min = 1, message = "入库明细至少有一条")
    @Schema(description = "入库明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SampleGarmentInboundLineCommand> items;
}