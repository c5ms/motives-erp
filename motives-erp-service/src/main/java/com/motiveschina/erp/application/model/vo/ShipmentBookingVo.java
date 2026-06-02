package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出运订舱单简要信息")
public class ShipmentBookingVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订舱单编号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "客户全称")
    private String customerName;

    @Schema(description = "最终客户ID")
    private Long finalCustomerId;

    @Schema(description = "最终客户简称")
    private String finalCustomerShortName;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "装运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

    @Schema(description = "到仓日期")
    private LocalDate warehouseDate;

    @Schema(description = "进仓编号")
    private String warehouseNo;

    @Schema(description = "进仓地址")
    private String warehouseAddress;

    @Schema(description = "交货日期")
    private LocalDate exportDate;

    @Schema(description = "状态")
    private ShipmentBookingStatus status;
}
