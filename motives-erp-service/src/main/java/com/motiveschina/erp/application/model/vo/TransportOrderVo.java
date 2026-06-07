package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.TransportMode;
import com.motiveschina.erp.domain.shipment.brokerage.TransportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "运输委托单简要信息")
public class TransportOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "委托单编号")
    private String no;

    @Schema(description = "出货账户ID")
    private Long companyId;

    @Schema(description = "出货账户名称")
    private String companyName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "客户全称")
    private String customerName;

    @Schema(description = "运输方式")
    private TransportMode transportMode;

    @Schema(description = "起运地地址")
    private String pickupAddress;

    @Schema(description = "目的地地址")
    private String deliveryAddress;

    @Schema(description = "要求完成日期")
    private LocalDate requiredCompletionDate;

    @Schema(description = "状态")
    private TransportOrderStatus status;
}
