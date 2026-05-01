package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.invoice.MaterialInvoiceCounterpartRegisterStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "物料发票对开登记单查询条件")
public class MaterialInvoiceCounterpartRegisterQuery {

    @Schema(description = "单据编号")
    private String no;

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "收款工厂ID")
    private Long paymentFactoryId;

    @Schema(description = "状态")
    private MaterialInvoiceCounterpartRegisterStatus status;

    @Schema(description = "登记日期开始")
    private LocalDate registerDateStart;

    @Schema(description = "登记日期结束")
    private LocalDate registerDateEnd;

    @Schema(description = "校验状态")
    private String validationStatus;
}
