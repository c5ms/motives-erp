package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.PaymentRequestAction;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.application.model.vo.PurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestStatus;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.domain.core.no.OrderNo;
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

    @Schema(description = "收款方-货代ID")
    private Long forwarderId;

    @Schema(description = "收款方-货代", accessMode = Schema.AccessMode.READ_ONLY)
    private ForwarderVo forwarder;

    @Schema(description = "收款方类型(OTHER_FEE专用)")
    private PayeeType payeeType;

    @Schema(description = "收款方ID(OTHER_FEE专用，根据payeeType判断是哪个收款方)")
    private Long payeeId;

    @Schema(description = "收款方名称(OTHER_FEE专用)", accessMode = Schema.AccessMode.READ_ONLY)
    private String payeeName;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "预付款抵扣合计（采购/加工付款，只读）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal advanceOffsetTotalAmount;

    @Schema(description = "预付款申请：已被核销抵扣的合计（只读）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal advanceConsumedAmount;

    @Schema(description = "预付款申请：剩余可抵扣金额（只读）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal advanceRemainingAmount;

    @Schema(description = "已付款费用关联扣除金额（只读）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal paidOtherFeeOffsetAmount;

    @Schema(description = "申请人ID")
    private Long applicantId;

    @Schema(description = "申请人姓名", accessMode = Schema.AccessMode.READ_ONLY)
    private String applicantName;

    @Schema(description = "申请部门ID")
    private Long applicantDeptId;

    @Schema(description = "申请部门名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String applicantDeptName;

    @Schema(description = "状态")
    private PaymentRequestStatus status;

    @Schema(description = "提交时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime submittedAt;

    @Schema(description = "付款时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime paidAt;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "采购单ID")
    private Long purchaseOrderId;

    @Schema(description = "采购单", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseOrderVo purchaseOrder;

    @Schema(description = "加工合同ID")
    private Long productionContractId;

    @Schema(description = "加工合同", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionContractVo productionContract;

    @Schema(description = "预付款比例")
    private BigDecimal advancePaymentRatio;

    @Schema(description = "合同总金额")
    private BigDecimal contractTotalAmount;

    @Schema(description = "关联的采购费结算单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PurchaseSettlementDto> materialSettlements;

    @Schema(description = "关联的加工费结算单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionSettlementDto> productionSettlements;

    @Schema(description = "关联的物流部门费用列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PaymentRequestLogisticsDeptDto> logisticsDepts;

    @Schema(description = "关联的船务费结算单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<LogisticsSettlementDto> logisticsSettlements;

    @Schema(description = "关联的费用登记列表(OTHER_FEE专用)", accessMode = Schema.AccessMode.READ_ONLY)
    private List<OtherFeeDto> otherFees;

    @Schema(description = "关联的调放样申请列表(SAMPLE_FEE专用)", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PurchaseSampleApplicationSimpleDto> sampleApplications;

    @Schema(description = "关联的关税结算单列表(TARIFF_SETTLEMENT专用)", accessMode = Schema.AccessMode.READ_ONLY)
    private List<TariffSettlementDto> tariffSettlements;

    @Schema(description = "预付款抵扣明细", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PaymentRequestAdvanceOffsetDto> advanceOffsets;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private PaymentRequestAction action;
}
