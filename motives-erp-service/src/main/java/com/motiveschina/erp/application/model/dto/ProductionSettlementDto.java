package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.ProductionSettlementAction;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "加工费结算单")
public class ProductionSettlementDto {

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

    @Schema(description = "加工合同ID")
    private Long productionContractId;

    @Schema(description = "加工合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionContractVo productionContract;

    @Schema(description = "加工工厂ID")
    private Long productionFactoryId;

    @Schema(description = "加工工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo productionFactory;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "公司ID")
    private Long companyId;

    @Schema(description = "公司", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "收款工厂ID")
    private Long paymentFactoryId;

    @Schema(description = "收款工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo paymentFactory;

    @Schema(description = "状态")
    private ProductionSettlementStatus status;

    @Schema(description = "总结算数量")
    private Integer totalSettledQty;

    @Schema(description = "出货单数量")
    private Integer shipmentCount;

    @Schema(description = "加工费结算金额")
    private BigDecimal totalSettledAmount;

    @Schema(description = "合同费用合计")
    private BigDecimal totalContractFeeAmount;

    @Schema(description = "扣补款总额")
    private BigDecimal totalSettlementFeeAmount;

    @Schema(description = "出货单扣补款")
    private BigDecimal totalShipmentFeeAmount;

    @Schema(description = "费用分摊金额")
    private BigDecimal totalAllocatedFeeAmount;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "本付款申请下已保存的预付款抵扣分摊金额（保存抵扣后落库，只读）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal allocatedAdvanceOffsetAmount;

    @Schema(description = "抵扣后应付金额（嵌套在付款申请详情时按本合同抵扣额比例分摊，只读）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal netPayableAfterAdvanceOffset;

    @Schema(description = "已选择的合同费用ID列表")
    private List<Long> contractFeeIds;

    @Schema(description = "关联的费用登记ID列表")
    private List<Long> otherFeeIds;

    @Schema(description = "关联的费用登记列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<OtherFeeDto> otherFees;

    @Schema(description = "关联费用登记金额合计")
    private BigDecimal totalOtherFeeAmount;

    @Schema(description = "已付款费用关联扣除金额")
    private BigDecimal paidOtherFeeOffsetAmount;

    @Schema(description = "合同费用列表（供选择）", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionContractFeeDto> contractFees;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "开票备注")
    private String invoiceRemark;

    @Schema(description = "结算日期")
    private LocalDate settlementDate;

    @Schema(description = "结算人")
    private String settler;

    @Schema(description = "关联的出货单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkShipmentDto> shipments;

    @Schema(description = "扣补款列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionSettlementFeeDto> settlementFees;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionSettlementAction action;

    @Schema(description = "是否已付款", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isPaid;
}
