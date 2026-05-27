package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "可出货采购计划查询条件")
public class AvailableScheduleQuery {

    @Schema(description = "合同编号")
    private String contractNo;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "订单编号")
    private String bulkOrderNo;

}