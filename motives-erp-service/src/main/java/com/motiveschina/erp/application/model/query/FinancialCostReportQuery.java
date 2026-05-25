package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.Region;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "财务成本报表查询条件")
public class FinancialCostReportQuery {

    @Schema(description = "生产区域（内部使用，用于区分国内/国外报表）")
    private Region productionRegion;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号ID")
    private Long styleId;

    @Schema(description = "船期开始")
    private LocalDate shipDateStart;

    @Schema(description = "船期结束")
    private LocalDate shipDateEnd;

    @Schema(description = "发票号（模糊搜索）")
    private String invoiceNo;

    @Schema(description = "成本单号（模糊搜索）")
    private String costNo;

    @Schema(description = "订单PO（模糊搜索）")
    private String orderPo;
}