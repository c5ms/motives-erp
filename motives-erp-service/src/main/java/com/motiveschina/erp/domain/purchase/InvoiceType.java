package com.motiveschina.erp.domain.purchase;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InvoiceType {

    VAT("增值税发票");

    private final String label;
}