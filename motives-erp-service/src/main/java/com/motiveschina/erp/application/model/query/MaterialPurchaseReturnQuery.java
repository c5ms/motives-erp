package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "采购退料单查询条件")
public class MaterialPurchaseReturnQuery {

    @Schema(description = "退料单编号")
    private String no;

    @Schema(description = "退料日期开始")
    private LocalDate returnDateStart;

    @Schema(description = "退料日期结束")
    private LocalDate returnDateEnd;

    @Schema(description = "状态")
    private MaterialPurchaseReturnStatus status;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "款式ID")
    private Long styleId;
}
