package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.MaterialPreparationVo;
import com.motiveschina.erp.application.model.vo.PurchaseContractVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanPurpose;
import com.motiveschina.erp.domain.purchase.plan.MaterialScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料满足计划")
public class MaterialScheduleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求计划ID")
    private Long planId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料价格ID")
    private Long materialPriceId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "大货订单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "备料单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPreparationVo preparation;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "计划数量")
    private BigDecimal scheduleQty;

    @Schema(description = "有效数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal effectiveQty;

    @Schema(description = "收料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal receivedQty;

    @Schema(description = "采购单价")
    private BigDecimal unitPrice;

    @Schema(description = "采购币种",accessMode = Schema.AccessMode.READ_ONLY)
    private String currency;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "采购目的")
    private MaterialPlanPurpose purpose;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseContractVo contract;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialScheduleStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "物料颜色", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialColor;

    @Schema(description = "物料尺码", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialSize;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

}
