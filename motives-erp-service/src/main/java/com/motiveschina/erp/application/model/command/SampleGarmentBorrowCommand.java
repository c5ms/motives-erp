package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.inventory.sample.BorrowObjectType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "样衣借样单命令")
public class SampleGarmentBorrowCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "借出数量（从明细汇总，仅用于前端显示）")
    private BigDecimal borrowQty;

    @NotNull(message = "借样人不能为空")
    @Schema(description = "借样人", requiredMode = Schema.RequiredMode.REQUIRED)
    private String borrower;

    @NotNull(message = "借样日期不能为空")
    @Schema(description = "借样日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate borrowDate;

    @NotNull(message = "借样对象不能为空")
    @Schema(description = "借样对象", requiredMode = Schema.RequiredMode.REQUIRED)
    private BorrowObjectType borrowObject;

    @Schema(description = "客户ID（borrowObject=CUSTOMER时必填）")
    private Long customerId;

    @Schema(description = "工厂ID（borrowObject=FACTORY时必填）")
    private Long factoryId;

    @Schema(description = "供应商ID（borrowObject=SUPPLIER时必填）")
    private Long supplierId;

    @NotNull(message = "归还日期不能为空")
    @Schema(description = "归还日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate returnDueDate;

    @Schema(description = "原因")
    private String reason;

    @NotNull(message = "借样明细不能为空")
    @Size(min = 1, message = "借样明细至少有一条")
    @Schema(description = "借样明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SampleGarmentBorrowItemCommand> items;
}