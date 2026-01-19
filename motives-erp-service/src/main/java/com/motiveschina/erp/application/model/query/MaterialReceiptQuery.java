package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.purchase.receipt.MaterialReceiptStatus;
import com.motiveschina.erp.domain.purchase.receipt.MaterialReceiptType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "收料单查询条件")
public class MaterialReceiptQuery {

    @Schema(description = "收料类型")
    private MaterialReceiptType type;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "收料单编号")
    private String no;

    @Schema(description = "收料日期开始")
    private LocalDate receiveDateStart;

    @Schema(description = "收料日期结束")
    private LocalDate receiveDateEnd;

    @Schema(description = "状态")
    private MaterialReceiptStatus status;
}
