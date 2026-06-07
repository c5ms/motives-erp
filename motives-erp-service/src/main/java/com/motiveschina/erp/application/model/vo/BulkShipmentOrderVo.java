package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.shipment.logistics.BulkShipmentOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "成衣走货单简要信息")
public class BulkShipmentOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "成衣走货单编号")
    private String no;

    @Schema(description = "进舱编号")
    private String loadingNo;

    @Schema(description = "卖方ID")
    private Long companyId;

    @Schema(description = "卖方简称")
    private String companyShortName;

    @Schema(description = "国外买方ID")
    private Long overseasBuyerCompanyId;

    @Schema(description = "国外买方简称")
    private String overseasBuyerCompanyShortName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出货日期")
    private LocalDate shipmentDate;

    @Schema(description = "状态")
    private BulkShipmentOrderStatus status;
}
