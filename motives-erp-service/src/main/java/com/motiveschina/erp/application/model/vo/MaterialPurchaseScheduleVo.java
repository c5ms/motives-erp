package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialSource;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "物料采购计划简单信息")
public class MaterialPurchaseScheduleVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求ID")
    private Long requestId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户款号")
    private String styleNo;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货物料ID")
    private Long bulkMaterialId;

    @Schema(description = "采购单ID")
    private Long purchaseOrderId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "物料类别")
    private MaterialCategory materialCategory;

    @Schema(description = "物料来源")
    private MaterialSource materialSource;

    @Schema(description = "收货工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "采购数量")
    private BigDecimal quantity;

    @Schema(description = "有效数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal effectiveQty;

    @Schema(description = "收货数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal receivedQty;

    @Schema(description = "退料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal returnedQty;

    @Schema(description = "是否已收货")
    private boolean isReceived;

    @Schema(description = "采购单价")
    private BigDecimal unitPrice;

    @Schema(description = "采购币种", accessMode = Schema.AccessMode.READ_ONLY)
    private String currency;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseScheduleStatus status;

    @Schema(description = "目的")
    private MaterialRequestPurpose purpose;

    @Schema(description = "备注")
    private String remark;
}

