package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;

import java.math.BigDecimal;

public record MaterialShipmentAgg(
    Integer itemNo,
    MaterialShipment first,
    BigDecimal shipQty,
    BigDecimal totalAmount,
    BigDecimal totalNet,
    BigDecimal totalGross,
    BigDecimal totalVol
) {
    public static MaterialShipmentAgg from(MaterialShipment s) {
        return new MaterialShipmentAgg(
            s.getItemNo(),
            s,
            nzDec(s.getExportQuantity()),
            nzDec(s.getTotalAmount()),
            nzDec(s.getTotalNetWeight()),
            nzDec(s.getTotalGrossWeight()),
            nzDec(s.getTotalVolume())
        );
    }

    public MaterialShipmentAgg merge(MaterialShipment s) {
        return new MaterialShipmentAgg(
            itemNo,
            first,
            shipQty.add(nzDec(s.getExportQuantity())),
            totalAmount.add(nzDec(s.getTotalAmount())),
            totalNet.add(nzDec(s.getTotalNetWeight())),
            totalGross.add(nzDec(s.getTotalGrossWeight())),
            totalVol.add(nzDec(s.getTotalVolume()))
        );
    }

    private static BigDecimal nzDec(BigDecimal b) {
        return b != null ? b : BigDecimal.ZERO;
    }
}
