package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemInvoiceUsageDetailDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class InvoiceMatchRequestInvoiceReceiptAllocationCommand {

    private Long materialPurchaseReceiptItemId;

    private List<InvoiceMatchRequestItemInvoiceUsageDetailDto> invoiceDetails = new ArrayList<>();
}
