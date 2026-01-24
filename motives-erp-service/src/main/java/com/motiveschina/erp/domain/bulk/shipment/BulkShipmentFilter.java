package com.motiveschina.erp.domain.bulk.shipment;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class BulkShipmentFilter {

    private Long bulkOrderId;
    private Long factoryId;
    private LocalDate shipmentDateFrom;
    private LocalDate shipmentDateTo;
    private String no;
}