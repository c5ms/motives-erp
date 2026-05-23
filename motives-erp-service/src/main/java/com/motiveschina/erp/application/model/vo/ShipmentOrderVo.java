package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出货单简要信息")
public class ShipmentOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货单编号")
    private String no;

    @Schema(description = "进舱编号")
    private String loadingNo;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "客户")
    private CustomerVo customer;

    @Schema(description = "出运进度")
    private ShipmentProgress shipmentProgress;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "交付日期")
    private LocalDate deliveryDate;

    @Schema(description = "启运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "发货人")
    private String shipper;

    @Schema(description = "收货人")
    private String consignee;

    @Schema(description = "收料工厂")
    private FactoryVo receiveFactory;

    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

    @Schema(description = "包装描述")
    private String packingDescription;
}
