package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.inventory.transaction.StockTransactionBiz;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "库存V2交易记录")
public class StockTransactionDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "方向：入库/出库")
    private StockTransactionType direction;

    @Schema(description = "操作类型")
    private StockTransactionBiz operation;

    @Schema(description = "变更数量")
    private BigDecimal changeQty;

    @Schema(description = "操作时间")
    private LocalDateTime transactionTime;

    @Schema(description = "业务日期（业务实际发生日期，如收料日期）")
    private LocalDate businessDate;
}
