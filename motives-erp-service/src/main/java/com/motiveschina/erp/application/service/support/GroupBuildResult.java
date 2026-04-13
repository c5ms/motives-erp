package com.motiveschina.erp.application.service.support;

import java.util.List;

public record GroupBuildResult(
    String supplierName,
    String supplierTaxNo,
    String incoterms,
    String supplierAddress,
    String paymentMethod,
    List<String[]> lineRows,
    List<String[]> packingRows,
    String packingTotalNetWeight,
    String packingTotalGrossWeight,
    String packingTotalVolume,
    String packingTotalCartonQty
) {}
