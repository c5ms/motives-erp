package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.PaymentRequestAction;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.payment.PaymentRequestStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "付款申请")
public class PaymentRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "单号")
    private OrderNo no;

    @Schema(description = "业务类型")
    private PaymentRequestBiz biz;

    @Schema(description = "付款方ID")
    private Long companyId;

    @Schema(description = "付款方", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "收款方-供应商ID")
    private Long supplierId;

    @Schema(description = "收款方-供应商", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "收款方-工厂ID")
    private Long factoryId;

    @Schema(description = "收款方-工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "状态")
    private PaymentRequestStatus status;

    @Schema(description = "提交时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime submittedAt;

    @Schema(description = "付款时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime paidAt;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "关联的采购费结算单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseSettlementDto> materialSettlements;

    @Schema(description = "关联的加工费结算单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionSettlementDto> productionSettlements;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private PaymentRequestAction action;
}