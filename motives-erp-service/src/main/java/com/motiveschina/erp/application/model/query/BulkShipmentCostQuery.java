package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "走货成本单查询条件")
public class BulkShipmentCostQuery {

    private Long customerId;

    private Long styleId;

    private String status;
}