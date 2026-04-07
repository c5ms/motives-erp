package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.material.request.MaterialRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料需求简单信息")
public class MaterialRequestVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息")
    private SupplierVo supplier;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式信息")
    private StyleVo style;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单编号")
    private String bulkOrderNo;

    @Schema(description = "大货订单")
    private BulkOrderVo bulkOrder;

    @Schema(description = "采购单ID")
    private Long purchaseOrderId;

    @Schema(description = "采购单编号")
    private String purchaseOrderNo;

    @Schema(description = "采购单")
    private MaterialPurchaseOrderVo purchaseOrder;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "采购数量")
    private BigDecimal purchaseQty;

    @Schema(description = "调拨数量")
    private BigDecimal transferQty;

    @Schema(description = "状态")
    private MaterialRequestStatus status;

    @Schema(description = "是否采购完成")
    private Boolean isCompleted;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;
}
