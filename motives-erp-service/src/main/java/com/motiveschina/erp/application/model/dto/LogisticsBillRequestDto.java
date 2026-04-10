package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.LogisticsBillRequestFeeType;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestPayeeType;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "物流账单")
public class LogisticsBillRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "账单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "费用类型")
    private LogisticsBillRequestFeeType feeType;

    @Schema(description = "费用总金额")
    private BigDecimal totalAmount;

    @Schema(description = "收款方ID")
    private Long forwarderId;

    @Schema(description = "收款方", accessMode = Schema.AccessMode.READ_ONLY)
    private ForwarderDto forwarderVo;

    @Schema(description = "收款方类型")
    private LogisticsBillRequestPayeeType payeeType;

    @Schema(description = "是否垫付")
    private Boolean advancePayment;

    @Schema(description = "备注")
    private String remark;

    @NotBlank(message = "币种不能为空")
    @Schema(description = "币种", requiredMode = Schema.RequiredMode.REQUIRED)
    private String currency;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private LogisticsBillRequestStatus status;

    @Schema(description = "物流明细列表")
    private List<LogisticsBillRequestItemDto> logisticsBillRequestItems;

    @Schema(description = "汇总条目列表")
    private List<LogisticsBillRequestEntryDto> entries;

    @Schema(description = "部门列表")
    private List<LogisticsBillRequestDeptDto> depts;

    @Schema(description = "付款状态: UNPAID-未付款, PARTIAL_PAID-部分付款, PAID-已付款")
    private String paymentStatus;
}
