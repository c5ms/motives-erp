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

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Schema(description = "款名")
    private String styleName;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单编号")
    private String bulkOrderNo;

    @Schema(description = "采购申请单ID")
    private Long purchaseRequestId;

    @Schema(description = "采购申请单编号")
    private String purchaseRequestNo;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "采购数量")
    private BigDecimal purchaseQty;

    @Schema(description = "调拨数量")
    private BigDecimal transferQty;

    @Schema(description = "状态")
    private MaterialRequestStatus status;

    @Schema(description = "是否采购完成")
    private Boolean isPurchased;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;
}
