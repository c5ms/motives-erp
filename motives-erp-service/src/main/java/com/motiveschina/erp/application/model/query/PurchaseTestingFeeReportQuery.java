package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.FeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购检测费统计表查询条件")
public class PurchaseTestingFeeReportQuery {

    @Schema(description = "付款月份开始")
    private String paymentMonthStart;

    @Schema(description = "付款月份结束")
    private String paymentMonthEnd;

    @Schema(description = "归属部门ID")
    private Long deptId;

    @Schema(description = "归属客户ID")
    private Long ownedCustomerId;

    @Schema(description = "收款方供应商ID")
    private Long supplierId;

    @Schema(description = "费用类型")
    private FeeType feeType;

}