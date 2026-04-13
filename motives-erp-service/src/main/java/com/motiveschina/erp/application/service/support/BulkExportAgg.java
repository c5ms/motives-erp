package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import java.math.BigDecimal;

public record BulkExportAgg(
    Integer itemNo,
    BulkShipment first,
    int shipQty,
    BigDecimal totalAmount,
    BigDecimal totalNet,
    BigDecimal totalGross,
    BigDecimal totalVol,
    int cartonQty
) {
    public static BulkExportAgg from(BulkShipment s) {
        int q = s.getShipQuantity() != null ? s.getShipQuantity() : 0;
        int c = s.getCartonQuantity() != null ? s.getCartonQuantity() : 0;
        return new BulkExportAgg(
            s.getItemNo(),
            s,
            q,
            nzDec(s.getTotalAmount()),
            nzDec(s.getTotalNetWeight()),
            nzDec(s.getTotalGrossWeight()),
            nzDec(s.getTotalVolume()),
            c
        );
    }

    public BulkExportAgg merge(BulkShipment s) {
        int q = s.getShipQuantity() != null ? s.getShipQuantity() : 0;
        int c = s.getCartonQuantity() != null ? s.getCartonQuantity() : 0;
        return new BulkExportAgg(
            itemNo,
            first,
            shipQty + q,
            totalAmount.add(nzDec(s.getTotalAmount())),
            totalNet.add(nzDec(s.getTotalNetWeight())),
            totalGross.add(nzDec(s.getTotalGrossWeight())),
            totalVol.add(nzDec(s.getTotalVolume())),
            cartonQty + c
        );
    }

    private static BigDecimal nzDec(BigDecimal b) {
        return b != null ? b : BigDecimal.ZERO;
    }
}
