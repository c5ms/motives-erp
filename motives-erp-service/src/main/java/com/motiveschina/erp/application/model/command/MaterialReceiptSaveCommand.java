package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "物料收货单保存命令")
public class MaterialReceiptSaveCommand {

    @Schema(description = "ID，更新时必填")
    private Long id;

    @Schema(description = "采购单号，创建时必填")
    private OrderNo orderNo;

    @Schema(description = "收料人")
    private String receiver;

    @Schema(description = "批次日期")
    private LocalDate batchDate;

    @Schema(description = "是否我司负责运输")
    private Boolean isOwnTransport;

    @Schema(description = "备注")
    private String remark;
}
