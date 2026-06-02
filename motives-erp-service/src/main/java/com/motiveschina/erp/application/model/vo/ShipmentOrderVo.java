package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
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

    @Schema(description = "卖方ID")
    private Long companyId;

    @Schema(description = "卖方简称")
    private String companyShortName;

    @Schema(description = "买方类型")
    private BuyerType buyerType;

    @Schema(description = "买方客户ID")
    private Long buyerCustomerId;

    @Schema(description = "买方客户简称")
    private String buyerCustomerShortName;

    @Schema(description = "买方主体ID")
    private Long buyerCompanyId;

    @Schema(description = "买方主体简称")
    private String buyerCompanyShortName;

    @Schema(description = "买方工厂ID")
    private Long buyerFactoryId;

    @Schema(description = "买方工厂名称")
    private String buyerFactoryName;

    @Schema(description = "收货方类型")
    private ConsigneeType consigneeType;

    @Schema(description = "收货方客户ID")
    private Long consigneeCustomerId;

    @Schema(description = "收货方客户简称")
    private String consigneeCustomerShortName;

    @Schema(description = "收货方工厂ID")
    private Long consigneeFactoryId;

    @Schema(description = "收货方工厂名称")
    private String consigneeFactoryName;

    @Schema(description = "最终客户ID")
    private Long finalCustomerId;

    @Schema(description = "最终客户简称")
    private String finalCustomerShortName;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出口日期")
    private LocalDate exportDate;

    @Schema(description = "启运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "状态")
    private ShipmentOrderStatus status;
}
