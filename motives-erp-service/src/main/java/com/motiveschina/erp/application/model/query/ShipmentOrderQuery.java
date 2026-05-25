package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.CustomsProgress;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出运委托查询条件")
public class ShipmentOrderQuery {

    @Schema(description = "委托编号（模糊）")
    private String no;

    @Schema(description = "报关类型")
    private CustomsType customsType;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "发票号（模糊，匹配关联走货计划）")
    private String invoiceNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "启运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "交付日期起")
    private LocalDate deliveryDateFrom;

    @Schema(description = "交付日期止")
    private LocalDate deliveryDateTo;

    @Schema(description = "状态")
    private ShipmentOrderStatus status;

    @Schema(description = "报关进度")
    private CustomsProgress customsProgress;
}
