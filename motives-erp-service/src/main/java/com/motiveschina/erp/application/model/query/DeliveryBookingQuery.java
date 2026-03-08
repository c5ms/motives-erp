package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "订舱查询")
public class DeliveryBookingQuery {

    @Schema(description = "订舱编号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "货物类型")
    private DeliveryGoodType goodType;

    @Schema(description = "报关模式")
    private DeliveryTradeMode tradeMode;

    @Schema(description = "创建开始日期")
    private LocalDate createAtStart;

    @Schema(description = "创建时间止")
    private LocalDate createAtEnd;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "发票号")
    private String invoiceNo;
}
