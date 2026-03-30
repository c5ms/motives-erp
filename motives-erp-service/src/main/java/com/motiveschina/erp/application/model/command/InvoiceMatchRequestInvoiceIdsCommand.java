package com.motiveschina.erp.application.model.command;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class InvoiceMatchRequestInvoiceIdsCommand {

    private List<Long> invoiceIds = new ArrayList<>();
}
