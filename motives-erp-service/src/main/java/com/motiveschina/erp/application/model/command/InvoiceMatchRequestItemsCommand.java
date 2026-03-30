package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class InvoiceMatchRequestItemsCommand {

    private List<InvoiceMatchRequestItemDto> items = new ArrayList<>();
}
