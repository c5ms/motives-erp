package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.shipment.exp.MaterialExport;

import java.math.BigDecimal;

public record MaterialExportAgg(
    Integer itemNo,
    MaterialExport first,
    BigDecimal shipQty,
    BigDecimal totalAmount,
    BigDecimal totalNet,
    BigDecimal totalGross,
    BigDecimal totalVol
) {
    public static MaterialExportAgg from(MaterialExport s) {
        return new MaterialExportAgg(
            s.getItemNo(),
            s,
            nzDec(s.getExportQuantity()),
            nzDec(s.getTotalAmount()),
            nzDec(s.getTotalNetWeight()),
            nzDec(s.getTotalGrossWeight()),
            nzDec(s.getTotalVolume())
        );
    }

    public MaterialExportAgg merge(MaterialExport s) {
        return new MaterialExportAgg(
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
