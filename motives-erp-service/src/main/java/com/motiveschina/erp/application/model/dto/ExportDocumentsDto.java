package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.service.shipment.ExportContract;
import com.motiveschina.erp.application.service.shipment.ExportDeclaration;
import com.motiveschina.erp.application.service.shipment.ExportInvoice;
import com.motiveschina.erp.application.service.shipment.ExportPackingList;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "出口单据")
public class ExportDocumentsDto {

    @Schema(description = "发票")
    private ExportInvoice invoice;

    @Schema(description = "装箱单")
    private ExportPackingList packingList;

    @Schema(description = "合同")
    private ExportContract contract;

    @Schema(description = "报关单")
    private ExportDeclaration declaration;

}