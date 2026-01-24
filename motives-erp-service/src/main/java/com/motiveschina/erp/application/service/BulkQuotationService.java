package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.application.model.dto.BulkQuotationItemDto;
import com.motiveschina.erp.application.model.query.QuotationQuery;
import com.motiveschina.erp.application.service.infrastructure.SerialGenerator;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.bulk.quotation.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkQuotationService {

    private final BulkQuotationRepository bulkQuotationRepository;
    private final BulkQuotationItemRepository bulkQuotationItemRepository;
    private final CustomerRepository customerRepository;
    private final SerialGenerator serialGenerator;

    @Transactional(rollbackFor = Exception.class)
    public BulkQuotation save(BulkQuotationDto dto) {
        var quotation = Optional.ofNullable(dto.getId())
            .map(bulkQuotationRepository::require)
            .orElseGet(BulkQuotation::new);

        if (quotation.isNew()) {
            quotation.setNo(ServiceUtils.nextNo(NoType.BULK_QUOTATION));
            quotation.setStatus(BulkQuotationStatus.DRAFT);

            for (var itemDto : CollectionUtils.emptyIfNull(dto.getItems())) {
                var item = quotation.createNewItem();
                item.setColor(itemDto.getColor());
                item.setQty(itemDto.getQty());
                item.setUnitCost(itemDto.getUnitCost());
                item.setUnitPrice(itemDto.getUnitPrice());
                item.setCurrency(itemDto.getCurrency());
                item.setIsReturn(itemDto.getIsReturn());
                item.setIncoterms(itemDto.getIncoterms());
                item.setRemark(itemDto.getRemark());
                item.calculateGp();
            }
        }

        quotation.setCustomer(customerRepository.require(dto.getCustomerId()));
        quotation.setSeason(dto.getSeason());
        quotation.setStyleNo(dto.getStyleNo());
        quotation.setProductName(dto.getProductName());
        quotation.setAttachment(dto.getAttachment());
        quotation.setRemark(dto.getRemark());
        quotation.setQuotationRound(dto.getQuotationRound());

        bulkQuotationRepository.save(quotation);
        return quotation;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var quotation = bulkQuotationRepository.require(id);
        AssertionUtils.must(quotation.getStatus() == BulkQuotationStatus.DRAFT, BulkQuotation.INVALID_STATUS);
        bulkQuotationRepository.delete(quotation);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkQuotation submit(Long id) {
        var quotation = bulkQuotationRepository.require(id);
        AssertionUtils.must(CollectionUtils.isNotEmpty(quotation.getItems()), BulkQuotation.NO_QUOTATION_ITEM);
        quotation.submit();
        bulkQuotationRepository.save(quotation);
        return quotation;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkQuotationItem> saveItems(Long quotationId, List<BulkQuotationItemDto> itemDtos) {
        var quotation = bulkQuotationRepository.require(quotationId);
        AssertionUtils.must(quotation.getStatus() == BulkQuotationStatus.DRAFT, BulkQuotation.INVALID_STATUS);
        var saved = new ArrayList<BulkQuotationItem>();

        for (BulkQuotationItemDto dto : itemDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(quotation::findItem)
                .orElseGet(quotation::createNewItem);

            item.setColor(dto.getColor());
            item.setQty(dto.getQty());
            item.setUnitCost(dto.getUnitCost());
            item.setUnitPrice(dto.getUnitPrice());
            item.setCurrency(dto.getCurrency());
            item.setIsReturn(dto.getIsReturn());
            item.setIncoterms(dto.getIncoterms());
            item.setRemark(dto.getRemark());
            item.calculateGp();

            saved.add(item);
            bulkQuotationItemRepository.save(item);
        }
        bulkQuotationRepository.save(quotation);

        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long quotationId, List<Long> itemIds) {
        var quotation = bulkQuotationRepository.require(quotationId);
        quotation.removeItems(itemIds);
        bulkQuotationRepository.save(quotation);
    }

    @Transactional(readOnly = true)
    public Page<BulkQuotation> query(QuotationQuery query, Pageable pageable) {
        var filter = BulkQuotationFilter.builder()
            .no(query.getNo())
            .customerId(query.getCustomerId())
            .season(query.getSeason())
            .styleNo(query.getStyleNo())
            .productName(query.getProductName())
            .status(query.getStatus())
            .build();
        return bulkQuotationRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<BulkQuotation> list(QuotationQuery query, Sort sort) {
        var filter = BulkQuotationFilter.builder()
            .no(query.getNo())
            .customerId(query.getCustomerId())
            .season(query.getSeason())
            .styleNo(query.getStyleNo())
            .productName(query.getProductName())
            .status(query.getStatus())
            .build();
        return bulkQuotationRepository.query(filter, sort);
    }
}

