package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.financial.SettlementRequestBizType;
import com.motiveschina.erp.domain.financial.SettlementRequestStatus;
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
@Schema(description = "出运结算")
public class DeliverySettlementDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "出运单ID")
    private Long deliveryId;

    @Schema(description = "出运单号")
    @Size(max = 50, message = "出运单号长度不能超过50个字符")
    private String deliveryNo;

    @Schema(description = "货运单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String deliveryOrderNo;

    @Schema(description = "发票号列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> invoiceNos;

    @Schema(description = "目的港", accessMode = Schema.AccessMode.READ_ONLY)
    @Size(max = 100, message = "目的港长度不能超过100个字符")
    private String destinationPort;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "结算业务类型")
    private SettlementRequestBizType type;

    @Schema(description = "合同金额")
    private BigDecimal contractAmount;

    @Schema(description = "应付总金额")
    private BigDecimal totalAmount;

    @Schema(description = "结算总金额")
    private BigDecimal settlementAmount;

    @Schema(description = "其他费用金额")
    private BigDecimal otherAmount;

    @Schema(description = "扣款金额")
    private BigDecimal deductionAmount;

    @Schema(description = "补款金额")
    private BigDecimal additionAmount;

    @Schema(description = "已付金额")
    private BigDecimal paidAmount;

    @Schema(description = "结算状态")
    private SettlementRequestStatus status;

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
    private List<SettlementRequestOrderDto> orders;
}
