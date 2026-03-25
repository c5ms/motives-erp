package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.InvoiceConverter;
import com.motiveschina.erp.application.model.dto.InvoiceDto;
import com.motiveschina.erp.application.model.query.InvoiceQuery;
import com.motiveschina.erp.application.service.support.InvoicePdfParser;
import com.motiveschina.erp.application.service.support.InvoicePdfParser.InvoicePdfParseResult;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceItem;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.financial.InvoiceStatus;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.NotFoundException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceConverter invoiceConverter;

    @Transactional(readOnly = true)
    public Page<InvoiceDto> query(InvoiceQuery query, Pageable pageable) {
        List<Long> excludeIds = query.getExcludeIds() == null ? List.of() : query.getExcludeIds().stream()
            .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        var spec = Specifications.query(Invoice.class)
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> b.like(root.get(Invoice.Fields.invoiceNo), "%" + query.getInvoiceNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getBuyName()), (root, q, b) -> b.like(root.get(Invoice.Fields.buyName), "%" + query.getBuyName().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getSellName()), (root, q, b) -> b.like(root.get(Invoice.Fields.sellName), "%" + query.getSellName().trim() + "%"))
            .and(!excludeIds.isEmpty(), (root, q, b) -> b.not(root.get("id").in(excludeIds)))
            .getSpec();
        return invoiceRepository.findAll(spec, pageable).map(invoiceConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<InvoiceDto> getById(Long id) {
        return invoiceRepository.findWithItemsById(id).map(invoiceConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceDto save(InvoiceDto dto) {
        Invoice entity;
        if (dto.getId() != null) {
            entity = invoiceRepository.findWithItemsById(dto.getId()).orElseThrow(NotFoundException::empty);
            if (entity.getStatus() == InvoiceStatus.SUBMITTED) {
                entity.setRemarks(dto.getRemarks());
                invoiceRepository.save(entity);
                return invoiceConverter.toDto(invoiceRepository.findWithItemsById(entity.getId()).orElse(entity));
            }
        } else {
            entity = new Invoice();
            entity.setStatus(InvoiceStatus.DRAFT);
        }

        entity.setInvoiceNo(dto.getInvoiceNo());
        entity.setInvoiceDate(dto.getInvoiceDate());
        entity.setBuyName(dto.getBuyName());
        entity.setBuyNo(dto.getBuyNo());
        entity.setSellName(dto.getSellName());
        entity.setSellNo(dto.getSellNo());
        entity.setAmount(dto.getAmount() != null ? dto.getAmount() : BigDecimal.ZERO);
        entity.setTax(dto.getTax() != null ? dto.getTax() : BigDecimal.ZERO);
        entity.setTotalPrice(dto.getTotalPrice() != null ? dto.getTotalPrice() : BigDecimal.ZERO);
        entity.setSurplusAmount(dto.getSurplusAmount());
        entity.setRemarks(dto.getRemarks());
        entity.setFileName(dto.getFileName());
        entity.setStatus(InvoiceStatus.DRAFT);

        invoiceConverter.replaceItemsFromDto(entity, dto.getItems());

        invoiceRepository.save(entity);
        return invoiceConverter.toDto(invoiceRepository.findWithItemsById(entity.getId()).orElse(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;
        var entity = invoiceRepository.findById(id).orElse(null);
        if (entity == null) return;
        AssertionUtils.must(entity.getStatus() == InvoiceStatus.DRAFT, "已提交不允许删除");
        invoiceRepository.delete(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceDto submit(Long id) {
        var entity = invoiceRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == InvoiceStatus.DRAFT, "只有草稿可提交");
        entity.setStatus(InvoiceStatus.SUBMITTED);
        invoiceRepository.save(entity);
        return invoiceConverter.toDto(invoiceRepository.findWithItemsById(entity.getId()).orElse(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceDto importPdf(InputStream inputStream, String originalFilename) {
        try {
            byte[] bytes = inputStream.readAllBytes();
            InvoicePdfParseResult result = InvoicePdfParser.parseInvoicePdf(bytes);
            Invoice invoice = result.invoice();
            invoice.setFileName(originalFilename);

            if (StringUtils.isNotBlank(invoice.getInvoiceNo())) {
                var no = invoice.getInvoiceNo().trim();
                invoice.setInvoiceNo(no);
                if (invoiceRepository.findByInvoiceNo(no).isPresent()) {
                    throw BusinessException.of("发票号已存在: " + no);
                }
            }

            invoice.getItems().clear();
            for (InvoiceItem item : result.items()) {
                item.setInvoice(invoice);
                invoice.getItems().add(item);
            }
            invoiceRepository.save(invoice);
            return invoiceConverter.toDto(invoiceRepository.findWithItemsById(invoice.getId()).orElse(invoice));
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("导入发票 PDF 失败: " + e.getMessage(), e);
        }
    }
}
