package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.develop.material.SampleMaterialPurchaseStatus;
import com.motiveschina.erp.domain.develop.material.SampleMaterialReceiveStatus;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "样料申请单")
public class SampleMaterialRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "申请单号")
    private String no;

    @Schema(description = "样品单ID")
    private Long sampleOrderId;

    @Schema(description = "样品单号")
    private String sampleOrderNo;

    @Schema(description = "样品BOM明细ID")
    private Long sampleBomId;

    @Schema(description = "申请类型")
    private SampleMaterialRequestType requestType;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料分类")
    private MaterialCategory category;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "采购单耗")
    private BigDecimal purchaseConsumption;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "采购数量")
    private BigDecimal purchaseQty;

    @Schema(description = "采购差异")
    private BigDecimal purchaseDiff;

    @Schema(description = "是否超采")
    private Boolean isOverPurchase;

    @Schema(description = "收货数量")
    private BigDecimal receivedQty;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "采购金额")
    private BigDecimal purchaseAmount;

    @Schema(description = "预期交期")
    private LocalDate expectedDate;

    @Schema(description = "采购日期")
    private LocalDate purchaseDate;

    @Schema(description = "收货日期")
    private LocalDate receivedDate;

    @Schema(description = "采购状态")
    private SampleMaterialPurchaseStatus purchaseStatus;

    @Schema(description = "收货状态")
    private SampleMaterialReceiveStatus receiveStatus;

    @Schema(description = "备注")
    private String remark;
}
