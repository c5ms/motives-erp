package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.CustomsProgress;
import com.motiveschina.erp.domain.core.model.CustomsResponsibility;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import com.motiveschina.erp.domain.core.model.ShipmentResponsibility;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料批次简单信息")
public class MaterialBatchVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "收料单ID")
    private Long materialReceiptId;

    @Schema(description = "收料单编号")
    private String materialReceiptNo;

    @Schema(description = "采购单条目ID")
    private Long purchaseOrderEntryId;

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

    @Schema(description = "预计数量（供应商出厂数量）")
    private BigDecimal expectedQty;

    @Schema(description = "实收数量（工厂实际收到数量）")
    private BigDecimal receiveQty;

    @Schema(description = "合同单价")
    private BigDecimal contractUnitPrice;

    @Schema(description = "结算数量")
    private BigDecimal settledQty;

    @Schema(description = "结算单价")
    private BigDecimal settledUnitPrice;

    @Schema(description = "结算金额")
    private BigDecimal settledAmount;

    @Schema(description = "开票单价")
    private BigDecimal invoiceUnitPrice;

    @Schema(description = "出运进度")
    private ShipmentProgress shipmentProgress;

    @Schema(description = "报关进度")
    private CustomsProgress customsProgress;
}
