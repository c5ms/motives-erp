package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.SettlementBizType;
import com.motiveschina.erp.domain.financial.SettlementStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "采购结算")
public class PurchaseSettlementDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "采购单ID")
    private Long purchaseOrderId;

    @Schema(description = "采购单号")
    @Size(max = 50, message = "采购单号长度不能超过50个字符")
    private String purchaseOrderNo;

    @Schema(description = "采购单合同号")
    @Size(max = 50, message = "采购单合同号长度不能超过50个字符")
    private String purchaseContractNo;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "结算业务类型")
    private SettlementBizType type;

    @Schema(description = "合同金额")
    private BigDecimal contractAmount;

    @Schema(description = "结算金额")
    private BigDecimal totalAmount;

    @Schema(description = "扣款金额")
    private BigDecimal deductionAmount;

    @Schema(description = "补款金额")
    private BigDecimal additionAmount;

    @Schema(description = "应付金额")
    private BigDecimal payableAmount;

    @Schema(description = "已付金额")
    private BigDecimal paidAmount;

    @Schema(description = "未付金额")
    private BigDecimal unpaidAmount;

    @Schema(description = "结算中金额")
    private BigDecimal pendingAmount;

    @Schema(description = "结算状态")
    private SettlementStatus status;

    @Schema(description = "付款币种")
    @Size(max = 20, message = "付款币种长度不能超过20个字符")
    private String currency;

    @Schema(description = "结汇方式")
    @Size(max = 50, message = "结汇方式长度不能超过50个字符")
    private String paymentMethod;

    @Schema(description = "其他费用是否已结算")
    private Boolean otherFeeSettled;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "结算单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SettlementOrderDto> orders;
}

