package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.MaterialPurchaseSettlementAction;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseReceiptVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlementStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "采购结算单")
public class MaterialPurchaseSettlementDto {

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

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseContractVo contract;

    @Schema(description = "状态")
    private MaterialPurchaseSettlementStatus status;

    @Schema(description = "结算总金额")
    private BigDecimal totalSettledAmount;

    @Schema(description = "合同附加费用合计")
    private BigDecimal totalContractFeeAmount;

    @Schema(description = "结算附加费用合计")
    private BigDecimal totalSettlementFeeAmount;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "本付款申请下已保存的预付款抵扣分摊金额（保存抵扣后落库，只读）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal allocatedAdvanceOffsetAmount;

    @Schema(description = "抵扣后应付金额（嵌套在付款申请详情时按本合同抵扣额比例分摊，只读）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal netPayableAfterAdvanceOffset;

    @Schema(description = "已选择的合同附加费用ID列表")
    private List<Long> contractFeeIds;

    @Schema(description = "结算附加费用列表")
    private List<MaterialPurchaseSettlementFeeDto> settlementFees;

    @Schema(description = "合同附加费用列表（供选择）", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseContractFeeDto> contractFees;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "开票备注")
    private String invoiceRemark;

    @Schema(description = "结算日期")
    private LocalDate settlementDate;

    @Schema(description = "结算人")
    private String settler;

    @Schema(description = "关联的收料单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseReceiptVo> receipts;

    @Schema(description = "按收料单分组的结算条目", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SettlementReceiptGroupDto> receiptGroups;

    @Schema(description = "结算条目列表（关联收料单条目）", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseReceiptItemDto> items;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseSettlementAction action;

    @Schema(description = "是否已付款", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isPaid;
}
