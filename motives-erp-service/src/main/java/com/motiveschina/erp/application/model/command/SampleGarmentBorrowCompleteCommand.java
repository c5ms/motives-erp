package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "样衣借出办结命令")
public class SampleGarmentBorrowCompleteCommand {

    @NotNull(message = "借样单ID不能为空")
    @Schema(description = "借样单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @NotNull(message = "归还记录不能为空")
    @Size(min = 1, message = "归还记录至少有一条")
    @Schema(description = "归还记录列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SampleGarmentBorrowRecordCommand> records;
}
