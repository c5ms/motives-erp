package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.logistics.BulkShipmentOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "出货单查询条件")
public class BulkShipmentOrderQuery {

    @Schema(description = "出货单编号（模糊）")
    private String no;

    @Schema(description = "进舱编号（模糊）")
    private String loadingNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "状态")
    private BulkShipmentOrderStatus status;

    @Schema(description = "状态列表")
    private List<BulkShipmentOrderStatus> statuses;

    @Schema(description = "出货日期-开始日期")
    private LocalDate shipmentDateFrom;

    @Schema(description = "出货日期-结束日期")
    private LocalDate shipmentDateTo;

    @Schema(description = "买方类型")
    private BuyerType buyerType;

    @Schema(description = "收货方类型")
    private ConsigneeType consigneeType;

    @Schema(description = "卖方ID")
    private Long companyId;

    @Schema(description = "最终客户ID")
    private Long finalCustomerId;
}
