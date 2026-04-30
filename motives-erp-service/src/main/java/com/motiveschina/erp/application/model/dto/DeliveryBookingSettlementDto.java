package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.DeliveryBookingSettlementAction;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.financial.settlement.DeliveryBookingSettlementStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "船务费结算单")
public class DeliveryBookingSettlementDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "结算单编号")
    private OrderNo no;

    @Schema(description = "出运订舱ID")
    private Long deliveryBookingId;

    @Schema(description = "出运订舱信息", accessMode = Schema.AccessMode.READ_ONLY)
    private DeliveryBookingVo deliveryBooking;

    @Schema(description = "付款方ID（公司抬头）")
    private Long payerId;

    @Schema(description = "付款方信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo payer;

    @Schema(description = "收款方ID（货代）")
    private Long payeeId;

    @Schema(description = "收款方信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ForwarderVo payee;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "状态")
    private DeliveryBookingSettlementStatus status;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "结算费用明细列表")
    private List<DeliveryBookingSettlementFeeDto> settlementFees;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "开票备注")
    private String invoiceRemark;

    @Schema(description = "结算日期")
    private LocalDate settlementDate;

    @Schema(description = "结算人")
    private String settler;

    @Schema(description = "付款申请ID")
    private Long paymentRequestId;

    @Schema(description = "是否已付款")
    private Boolean isPaid;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private DeliveryBookingSettlementAction action;
}
