package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowTarget;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "样衣借出单据保存命令")
public class SampleGarmentBorrowCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @NotNull(message = "借样对象类型不能为空")
    @Schema(description = "借样对象类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private SampleGarmentBorrowTarget borrowTarget;

    @NotNull(message = "仓库不能为空")
    @Schema(description = "仓库ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long warehouseId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "借样人")
    private String borrower;

    @Schema(description = "借样日期")
    private LocalDate borrowDate;

    @Schema(description = "借样原因")
    private String reason;

    @Schema(description = "归还期限")
    private LocalDate returnDueDate;

    @NotNull(message = "借样明细不能为空")
    @Size(min = 1, message = "借样明细至少有一条")
    @Schema(description = "借样明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SampleGarmentBorrowLineCommand> items;
}
