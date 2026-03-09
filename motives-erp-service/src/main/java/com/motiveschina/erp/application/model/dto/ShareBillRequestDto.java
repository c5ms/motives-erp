package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.ShareBillRequestFeeType;
import com.motiveschina.erp.domain.financial.ShareBillRequestPayeeType;
import com.motiveschina.erp.domain.financial.ShareBillRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "共享账单")
public class ShareBillRequestDto {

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
    private ShareBillRequestFeeType feeType;

    @Schema(description = "费用总金额")
    private BigDecimal totalAmount;

    @Schema(description = "付款方ID")
    private Long companyId;

    @Schema(description = "付款方", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyDto companyVo;

    @Schema(description = "收款方ID")
    private Long forwarderId;

    @Schema(description = "收款方", accessMode = Schema.AccessMode.READ_ONLY)
    private ForwarderDto forwarderVo;

    @Schema(description = "收款方类型")
    private ShareBillRequestPayeeType payeeType;

    @Schema(description = "是否垫付")
    private Boolean advancePayment;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private ShareBillRequestStatus status;

    @Schema(description = "物流明细列表")
    private List<ShareLogisticsBillDto> logisticsBills;
}

