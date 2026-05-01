package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestEntryType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物流账单汇总条目")
public class LogisticsBillRequestEntryDto {

    @Schema(description = "部门ID")
    private Long deptId;

    @Schema(description = "部门名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String deptName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称", accessMode = Schema.AccessMode.READ_ONLY)
    private String customerShortName;

    @Schema(description = "类型：运费/税金")
    private LogisticsBillRequestEntryType type;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "票数")
    private Integer ticketCount;
}

