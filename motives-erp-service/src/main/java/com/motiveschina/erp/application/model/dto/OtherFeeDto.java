package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.otherfee.OtherFeeCostStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.FeeRelationType;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeAllocationStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeSettlementFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.SettlementType;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.domain.core.model.FeeType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "费用登记单")
public class OtherFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "单据编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "单据日期")
    @NotNull(message = "单据日期不能为空")
    private String billDate;

    @Schema(description = "费用类型")
    private FeeType feeType;

    @Schema(description = "费用金额")
    @NotNull(message = "费用金额不能为空")
    private BigDecimal amount;

    @Schema(description = "币种")
    @NotNull(message = "币种不能为空")
    private String currency;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "关联类型")
    private FeeRelationType feeRelationType;

    @Schema(description = "归属客户ID")
    private Long ownedCustomerId;

    @Schema(description = "归属客户名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String ownedCustomerName;

    @Schema(description = "大货订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkOrderNo;

    @Schema(description = "大货订单客户", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkOrderCustomerName;

    @Schema(description = "用户ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long userId;

    @Schema(description = "用户部门", accessMode = Schema.AccessMode.READ_ONLY)
    private Long deptId;

    @Schema(description = "公司抬头ID")
    private Long payerCompanyId;

    @Schema(description = "公司抬头名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String payerCompanyName;

    @Schema(description = "收款方类型")
    private PayeeType payeeType;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String supplierName;

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "加工厂名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String factoryName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String customerName;

    @Schema(description = "货代ID")
    private Long forwarderId;

    @Schema(description = "货代名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String forwarderName;

    @Schema(description = "第三方公司ID")
    private Long thirdPartyCompanyId;

    @Schema(description = "第三方公司名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String thirdPartyCompanyName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private OtherFeeStatus status;

    @Schema(description = "付款申请ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long paymentRequestId;

    @Schema(description = "付款申请编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String paymentRequestNo;

    @Schema(description = "是否已付款", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isPaid;

    @Schema(description = "成本计入状态", accessMode = Schema.AccessMode.READ_ONLY)
    private OtherFeeCostStatus costStatus;

    @Schema(description = "关联成本单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long costId;

    @Schema(description = "关联成本单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String costNo;

    @Schema(description = "业务人员名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String userName;

    @Schema(description = "部门名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String deptName;

    @Schema(description = "采购结算单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long purchaseSettlementId;

    @Schema(description = "采购结算单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String purchaseSettlementNo;

    @Schema(description = "加工费结算单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long productionSettlementId;

    @Schema(description = "加工费结算单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String productionSettlementNo;

    @Schema(description = "结算类型", accessMode = Schema.AccessMode.READ_ONLY)
    private SettlementType settlementType;

    @Schema(description = "结算关联状态", accessMode = Schema.AccessMode.READ_ONLY)
    private OtherFeeSettlementFeeStatus settlementFeeStatus;

    @Schema(description = "已付款费用关联扣除金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal settlementPaidOffsetAmount;

    @Schema(description = "已分摊金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal allocatedAmount;

    @Schema(description = "分摊状态", accessMode = Schema.AccessMode.READ_ONLY)
    private OtherFeeAllocationStatus allocationStatus;
}

