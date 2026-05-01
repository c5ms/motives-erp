package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InvoiceDto;
import com.motiveschina.erp.application.model.dto.InvoiceItemDto;
import com.motiveschina.erp.application.model.dto.InvoiceReceiptUsageDetailDto;
import com.motiveschina.erp.domain.financial.invoice.Invoice;
import com.motiveschina.erp.domain.financial.invoice.InvoiceItem;
import com.motiveschina.erp.domain.financial.invoice.InvoiceReceiptUsageDetail;
import com.motiveschina.erp.domain.financial.invoice.InvoiceReceiptUsageDetailRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InvoiceConverter {

    private final InvoiceReceiptUsageDetailRepository invoiceReceiptUsageDetailRepository;
    private final MaterialPurchaseSettlementRepository settlementRepository;
    private final MaterialPurchaseReceiptRepository receiptRepository;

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
        dto.setTaxRate(entity.getTaxRate());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setMatchedAmount(entity.getMatchedAmount());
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

        var usageDetails = invoiceReceiptUsageDetailRepository.findAllByInvoiceId(entity.getId());
        dto.setUsageDetails(buildUsageDetailDtos(usageDetails));

        return dto;
    }

    private List<InvoiceReceiptUsageDetailDto> buildUsageDetailDtos(List<InvoiceReceiptUsageDetail> details) {
        if (details == null || details.isEmpty()) {
            return new ArrayList<>();
        }

        var settlementIds = details.stream()
            .map(InvoiceReceiptUsageDetail::getMaterialPurchaseSettlementId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        var receiptIds = details.stream()
            .map(InvoiceReceiptUsageDetail::getMaterialPurchaseReceiptId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        Map<Long, MaterialPurchaseSettlement> settlementMap = Map.of();
        Map<Long, MaterialPurchaseReceipt> receiptMap = Map.of();

        if (!settlementIds.isEmpty()) {
            settlementMap = settlementRepository.findAllById(settlementIds).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(MaterialPurchaseSettlement::getId, s -> s, (a, b) -> a));
        }
        if (!receiptIds.isEmpty()) {
            receiptMap = receiptRepository.findAllById(receiptIds).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(MaterialPurchaseReceipt::getId, r -> r, (a, b) -> a));
        }

        final var finalSettlementMap = settlementMap;
        final var finalReceiptMap = receiptMap;

        var list = new ArrayList<InvoiceReceiptUsageDetailDto>(details.size());
        for (InvoiceReceiptUsageDetail d : details) {
            if (d == null) {
                continue;
            }
            var dto = new InvoiceReceiptUsageDetailDto();
            dto.setMaterialPurchaseSettlementId(d.getMaterialPurchaseSettlementId());
            dto.setMaterialPurchaseReceiptId(d.getMaterialPurchaseReceiptId());
            dto.setMaterialPurchaseReceiptItemId(d.getMaterialPurchaseReceiptItemId());
            dto.setUsedAmountWithTax(d.getUsedAmountWithTax());
            dto.setCreateAt(d.getCreateAt());

            var settlement = finalSettlementMap.get(d.getMaterialPurchaseSettlementId());
            if (settlement != null && settlement.getNo() != null) {
                dto.setSettlementNo(settlement.getNo().toString());
            }

            var receipt = finalReceiptMap.get(d.getMaterialPurchaseReceiptId());
            if (receipt != null) {
                if (receipt.getNo() != null) {
                    dto.setReceiptNo(receipt.getNo().toString());
                }
                if (receipt.getSupplier() != null) {
                    dto.setSupplierName(receipt.getSupplier().getShortName() != null
                        ? receipt.getSupplier().getShortName()
                        : receipt.getSupplier().getName());
                }
            }

            list.add(dto);
        }
        return list;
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
}
