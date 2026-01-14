package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.FactoryMaterialReceiptStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "工厂收料单查询条件")
public class FactoryMaterialReceiptQuery {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "收料单编号")
    private String no;

    @Schema(description = "收料日期开始")
    private LocalDate receiptDateStart;

    @Schema(description = "收料日期结束")
    private LocalDate receiptDateEnd;

    @Schema(description = "状态")
    private FactoryMaterialReceiptStatus status;
}
