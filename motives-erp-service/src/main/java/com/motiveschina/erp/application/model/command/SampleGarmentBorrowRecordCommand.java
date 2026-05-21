package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecordType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "样衣借出操作记录命令")
public class SampleGarmentBorrowRecordCommand {

    @NotNull(message = "借样明细ID不能为空")
    @Schema(description = "借样明细ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long borrowLineId;

    @NotNull(message = "操作类型不能为空")
    @Schema(description = "操作类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private SampleGarmentBorrowRecordType operationType;

    @NotNull(message = "操作数量不能为空")
    @Schema(description = "操作数量（整数）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer qty;

    @Schema(description = "备注")
    private String remark;
}
