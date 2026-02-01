package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.MaterialPrepOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseStatus;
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
@Schema(description = "物料采购计划")
public class MaterialPurchaseDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求ID")
    private Long requestId;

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
    private MaterialPrepOrderVo preparation;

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
    private MaterialRequestPurpose purpose;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseContractVo contract;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseStatus status;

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
