package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.SettlementRequestBizType;
import com.motiveschina.erp.domain.financial.SettlementRequestOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "结算单")
public class SettlementRequestOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "结算单编号")
    private String no;

    @Schema(description = "结算ID")
    private Long settlementId;

    @Schema(description = "支付单ID")
    private Long paymentOrderId;

    @Schema(description = "结算业务类型")
    private SettlementRequestBizType type;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "物料金额")
    private BigDecimal amount;

    @Schema(description = "其他费用金额")
    private BigDecimal otherAmount;

    @Schema(description = "扣款金额")
    private BigDecimal deductionAmount;

    @Schema(description = "补款金额")
    private BigDecimal additionAmount;

    @Schema(description = "结算币种")
    private String currency;

    @Schema(description = "结汇方式")
    private String paymentMethod;

    @Schema(description = "状态")
    private SettlementRequestOrderStatus status;

    @Schema(description = "是否存在其他费用")
    private Boolean hasOtherFee;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
