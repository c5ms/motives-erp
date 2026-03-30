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
        InvoiceQuery qy = query == null ? new InvoiceQuery() : query;
        List<Long> excludeIds = qy.getExcludeIds() == null ? List.of() : qy.getExcludeIds().stream()
            .filter(Objects::nonNull).distinct().toList();
        var spec = Specifications.query(Invoice.class)
            .and(StringUtils.isNotBlank(qy.getInvoiceNo()), (root, q, b) -> b.like(root.get(Invoice.Fields.invoiceNo), "%" + qy.getInvoiceNo().trim() + "%"))
            .and(StringUtils.isNotBlank(qy.getBuyName()), (root, q, b) -> b.like(root.get(Invoice.Fields.buyName), "%" + qy.getBuyName().trim() + "%"))
            .and(StringUtils.isNotBlank(qy.getSellName()), (root, q, b) -> b.like(root.get(Invoice.Fields.sellName), "%" + qy.getSellName().trim() + "%"))
            .and(qy.getStatus() != null, (root, q, b) -> b.equal(root.get(Invoice.Fields.status), qy.getStatus()))
            .getSpec();
        return invoiceRepository.findAll(spec, pageable).map(invoiceConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<InvoiceDto> queryForInvoiceMatchRequest(InvoiceQuery query, Pageable pageable) {
        InvoiceQuery qy = query == null ? new InvoiceQuery() : query;
        List<Long> excludeIds = qy.getExcludeIds() == null ? List.of() : qy.getExcludeIds().stream()
            .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        var spec = Specifications.query(Invoice.class)
            .and(StringUtils.isNotBlank(qy.getInvoiceNo()), (root, q, b) -> b.like(root.get(Invoice.Fields.invoiceNo), "%" + qy.getInvoiceNo().trim() + "%"))
            .and(StringUtils.isNotBlank(qy.getBuyName()), (root, q, b) -> b.like(root.get(Invoice.Fields.buyName), "%" + qy.getBuyName().trim() + "%"))
            .and(StringUtils.isNotBlank(qy.getSellName()), (root, q, b) -> b.like(root.get(Invoice.Fields.sellName), "%" + qy.getSellName().trim() + "%"))
            .and(true, (root, q, b) -> b.equal(root.get(Invoice.Fields.status), InvoiceStatus.SUBMITTED))
            .and(true, (root, q, b) -> b.and(
                b.isNotNull(root.get(Invoice.Fields.surplusAmount)),
                b.gt(root.get(Invoice.Fields.surplusAmount), BigDecimal.ZERO)))
            .and(!excludeIds.isEmpty(), (root, q, b) -> b.not(root.get("id").in(excludeIds)))
            .getSpec();
        return invoiceRepository.findAll(spec, pageable).map(invoiceConverter::toDto);
    }


    @Transactional(readOnly = true)
    public Optional<InvoiceDto> getById(Long id) {
        return invoiceRepository.findById(id).map(invoiceConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceDto save(InvoiceDto dto) {
        Invoice entity = Optional.ofNullable(dto.getId())
                .flatMap(invoiceRepository::findById)
                .orElseGet(Invoice::create);
        entity.setRemarks(dto.getRemarks());
        invoiceRepository.save(entity);
        return invoiceConverter.toDto(entity);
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
        return invoiceConverter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceDto cancelInvoice(Long id) {
        var entity = invoiceRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == InvoiceStatus.SUBMITTED, "只有已提交发票可取消");
        entity.setStatus(InvoiceStatus.CANCEL);
        invoiceRepository.save(entity);
        return invoiceConverter.toDto(entity);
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

            for (InvoiceItem item : result.items()) {
                item.setInvoice(invoice);
                invoice.getItems().add(item);
            }
            invoice.setTaxRate(invoice.computeTaxRate());
            invoiceRepository.save(invoice);
            return invoiceConverter.toDto(invoice);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("导入发票 PDF 失败: " + e.getMessage(), e);
        }
    }
}
