package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出运委托查询条件")
public class DeliveryRequestQuery {

    @Schema(description = "委托编号（模糊）")
    private String no;

    @Schema(description = "贸易方式")
    private DeliveryTradeMode tradeMode;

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

    @Schema(description = "船期起")
    private LocalDate shipDateFrom;

    @Schema(description = "船期止")
    private LocalDate shipDateTo;

    @Schema(description = "状态")
    private DeliveryRequestStatus status;
}
