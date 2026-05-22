package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出货单查询条件")
public class ShipmentOrderQuery {

    @Schema(description = "出货单编号（模糊）")
    private String no;

    @Schema(description = "进舱编号（模糊）")
    private String loadingNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "状态")
    private ShipmentOrderStatus status;

    @Schema(description = "交付日期起")
    private LocalDate deliveryDateFrom;

    @Schema(description = "交付日期止")
    private LocalDate deliveryDateTo;
}
