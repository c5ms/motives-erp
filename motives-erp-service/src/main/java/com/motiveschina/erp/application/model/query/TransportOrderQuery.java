package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.TransportMode;
import com.motiveschina.erp.domain.shipment.brokerage.TransportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "运输委托单查询条件")
public class TransportOrderQuery {

    @Schema(description = "委托单编号（模糊）")
    private String no;

    @Schema(description = "出货账户ID")
    private Long companyId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "运输方式")
    private TransportMode transportMode;

    @Schema(description = "状态")
    private TransportOrderStatus status;

    @Schema(description = "状态列表")
    private List<TransportOrderStatus> statuses;
}
