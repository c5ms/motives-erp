package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "出运订舱单查询条件")
public class ShipmentBookingQuery {

    @Schema(description = "订舱单编号（模糊）")
    private String no;

    @Schema(description = "出货账户ID")
    private Long companyId;

    @Schema(description = "出货线路")
    private BusinessMode businessMode;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "状态")
    private ShipmentBookingStatus status;

    @Schema(description = "状态列表")
    private List<ShipmentBookingStatus> statuses;

    @Schema(description = "到仓日期起")
    private LocalDate warehouseDateFrom;

    @Schema(description = "到仓日期止")
    private LocalDate warehouseDateTo;

    @Schema(description = "交货日期起")
    private LocalDate deliveryDateFrom;

    @Schema(description = "交货日期止")
    private LocalDate deliveryDateTo;
}
