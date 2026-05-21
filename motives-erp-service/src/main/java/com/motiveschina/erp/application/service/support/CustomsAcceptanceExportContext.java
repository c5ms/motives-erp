package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.shipment.singwindow.CusDeclareGood;
import com.motiveschina.erp.domain.core.model.GoodType;
import java.util.List;

public record CustomsAcceptanceExportContext(
    String supplierName,
    String invoiceDate,
    String supplierTaxNo,
    String incoterms,
    String supplierAddress,
    String paymentMethod,
    String invoiceNo,
    String currency,
    String shipFrom,
    String destination,
    String transportMode,
    String sellerNameEn,
    String sellerAddressEn,
    String sellerNameCn,
    String buyerNameEn,
    String buyerNameCn,
    String buyerAddressEn,
    List<String[]> lineRows,
    List<String[]> packingRows,
    String packingTotalNetWeight,
    String packingTotalGrossWeight,
    String packingTotalVolume,
    String packingTotalCartonQty,
    List<CusDeclareGood> cusDeclareGoods,
    GoodType goodType
) {}
