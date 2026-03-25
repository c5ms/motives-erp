package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InvoiceDto;
import com.motiveschina.erp.application.model.dto.InvoiceItemDto;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class InvoiceConverter {

    public InvoiceDto toDto(Invoice entity) {
        if (entity == null) {
            return null;
        }
        var dto = new InvoiceDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setStatus(entity.getStatus());

        dto.setInvoiceNo(entity.getInvoiceNo());
        dto.setInvoiceDate(entity.getInvoiceDate());
        dto.setBuyName(entity.getBuyName());
        dto.setBuyNo(entity.getBuyNo());
        dto.setSellName(entity.getSellName());
        dto.setSellNo(entity.getSellNo());
        dto.setAmount(entity.getAmount());
        dto.setTax(entity.getTax());
        dto.setTotalPrice(entity.getTotalPrice());
        dto.setSurplusAmount(entity.getSurplusAmount());
        dto.setRemarks(entity.getRemarks());
        dto.setFileName(entity.getFileName());

        List<InvoiceItemDto> itemDtos = new ArrayList<>();
        List<InvoiceItem> items = entity.getItems();
        if (items != null) {
            for (InvoiceItem it : items) {
                itemDtos.add(itemToDto(it));
            }
        }
        dto.setItems(itemDtos);
        return dto;
    }

    public InvoiceItemDto itemToDto(InvoiceItem entity) {
        if (entity == null) {
            return null;
        }
        var d = new InvoiceItemDto();
        d.setId(entity.getId());
        d.setVersion(entity.getVersion());
        d.setCreateAt(entity.getCreateAt());
        d.setUpdateAt(entity.getUpdateAt());
        d.setName(entity.getName());
        d.setSize(entity.getSize());
        d.setUnit(entity.getUnit());
        d.setNumber(entity.getNumber());
        d.setPrice(entity.getPrice());
        d.setPriceText(entity.getPrice() != null ? entity.getPrice().toPlainString() : null);
        d.setAmount(entity.getAmount());
        d.setRate(entity.getRate());
        d.setTax(entity.getTax());
        d.setSurplusQty(entity.getSurplusQty());
        d.setSurplusAmount(entity.getSurplusAmount());
        return d;
    }

    /**
     * 用 DTO 明细替换实体上的明细（orphanRemoval 会删除被移出的旧行）。
     */
    public void replaceItemsFromDto(Invoice invoice, List<InvoiceItemDto> itemDtos) {
        invoice.getItems().clear();
        if (itemDtos == null) {
            return;
        }
        for (InvoiceItemDto d : itemDtos) {
            if (d == null) {
                continue;
            }
            InvoiceItem it = new InvoiceItem();
            it.setName(d.getName());
            it.setSize(d.getSize());
            it.setUnit(d.getUnit());
            it.setNumber(d.getNumber() != null ? d.getNumber() : it.getNumber());
            it.setPrice(d.getPrice() != null ? d.getPrice() : it.getPrice());
            it.setAmount(d.getAmount() != null ? d.getAmount() : it.getAmount());
            it.setRate(d.getRate() != null ? d.getRate() : it.getRate());
            it.setTax(d.getTax() != null ? d.getTax() : it.getTax());
            it.setSurplusQty(d.getSurplusQty());
            it.setSurplusAmount(d.getSurplusAmount());
            it.setInvoice(invoice);
            invoice.getItems().add(it);
        }
    }
}
