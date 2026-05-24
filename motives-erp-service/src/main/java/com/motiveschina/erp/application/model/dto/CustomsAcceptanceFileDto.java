package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.GoodType;
import lombok.Data;

@Data
public class CustomsAcceptanceFileDto {
    private Long id;
    private GoodType goodType;
    private String invoiceNo;
    private String groupInvoiceNo;
    private String groupSplitLabel;
    private Long groupEmlHeadId;
}
