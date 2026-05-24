package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.GoodType;
import lombok.Data;

import java.util.List;

@Data
public class ExportDeclareDto {
    private Long id;
    private GoodType goodType;
    private String invoiceNo;
    private String groupInvoiceNo;
    private String groupSplitLabel;
    private Long groupEmlHeadId;
    private String groupEmlNo;
}
