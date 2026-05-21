package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.CustomsProgress;
import com.motiveschina.erp.domain.core.model.InvoiceProgress;
import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "收料批次查询条件")
public class MaterialBatchQuery {

    @Schema(description = "收料单号")
    private String materialReceiptNo;

    @Schema(description = "采购单号")
    private String purchaseOrderNo;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "收货工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "公司主体ID")
    private Long companyId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "结算进度")
    private SettlementProgress settlementProgress;

    @Schema(description = "开票进度")
    private InvoiceProgress invoiceProgress;

    @Schema(description = "出运进度")
    private ShipmentProgress shipmentProgress;

    @Schema(description = "报关进度")
    private CustomsProgress customsProgress;
}
