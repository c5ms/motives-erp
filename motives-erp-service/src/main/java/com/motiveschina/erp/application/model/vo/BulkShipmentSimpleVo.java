package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "走货简要信息（核料选择）")
public class BulkShipmentSimpleVo {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "走货日期")
    private LocalDate shipDate;

    @Schema(description = "走货数量")
    private Integer shipQuantity;

    @Schema(description = "款号")
    private String styleStyleNo;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "工厂简称")
    private String factoryShortName;

    @Schema(description = "订单号")
    private String bulkOrderNo;
}
