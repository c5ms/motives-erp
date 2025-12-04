package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.QuotationDto;
import com.motiveschina.erp.application.model.query.QuotationQuery;
import com.motiveschina.erp.application.service.support.SerialTemplate;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.Quotation;
import com.motiveschina.erp.domain.order.QuotationFilter;
import com.motiveschina.erp.domain.order.QuotationRepository;
import com.motiveschina.erp.domain.order.QuotationStatus;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class QuotationService {

    private final QuotationRepository quotationRepository;
    private final CustomerRepository customerRepository;
    private final SerialTemplate serialTemplate;

    @Transactional(rollbackFor = Exception.class)
    public Quotation save(QuotationDto dto) {
        var quotation = Optional.ofNullable(dto.getId())
            .map(quotationRepository::require)
            .orElseGet(Quotation::new);

        if (quotation.isNew()) {
            quotation.setCustomer(customerRepository.require(dto.getCustomerId()));
            quotation.setNo(serialTemplate.nextSerialNumberString(NoType.QUOTATION));
            quotation.setStatus(QuotationStatus.DRAFT);
            quotation.setQuotationRound(1);
        }

        quotation.setSeason(dto.getSeason());
        quotation.setStyleNo(dto.getStyleNo());
        quotation.setProductName(dto.getProductName());
        quotation.setAttachment(dto.getAttachment());
        quotation.setRemark(dto.getRemark());
        quotation.setQuotationRound(dto.getQuotationRound());

        for (var itemDto : CollectionUtils.emptyIfNull(dto.getItems())) {
            var item = quotation.findItem(itemDto.getId()).orElseGet(quotation::createNewItem);
            item.setColor(itemDto.getColor());
            item.setQty(itemDto.getQty());
            item.setUnitCost(itemDto.getUnitCost());
            item.setUnitPrice(itemDto.getUnitPrice());
            item.setCurrency(itemDto.getCurrency());
            item.setIsReturn(itemDto.getIsReturn());
            item.setIncoterms(itemDto.getIncoterms());
            item.calculateGp();
            item.setQuotation(quotation);
            item.setRemark(itemDto.getRemark());
        }

        quotationRepository.save(quotation);
        return quotation;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var quotation = quotationRepository.require(id);
        AssertionUtils.must(quotation.getStatus() == QuotationStatus.DRAFT, Quotation.INVALID_STATUS);
        quotationRepository.delete(quotation);
    }

    @Transactional(rollbackFor = Exception.class)
    public Quotation submit(Long id) {
        var quotation = quotationRepository.require(id);
        quotation.submit();
        quotationRepository.save(quotation);
        return quotation;
    }

    @Transactional(rollbackFor = Exception.class)
    public Quotation enable(Long id) {
        var quotation = quotationRepository.require(id);
        quotation.enable();
        quotationRepository.save(quotation);
        return quotation;
    }

    @Transactional(rollbackFor = Exception.class)
    public Quotation disable(Long id) {
        var quotation = quotationRepository.require(id);
        quotation.disable();
        quotationRepository.save(quotation);
        return quotation;
    }

    @Transactional(readOnly = true)
    public Page<Quotation> query(QuotationQuery query, Pageable pageable) {
        var filter = QuotationFilter.builder()
            .no(query.getNo())
            .customerId(query.getCustomerId())
            .season(query.getSeason())
            .styleNo(query.getStyleNo())
            .productName(query.getProductName())
            .status(query.getStatus())
            .build();
        return quotationRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<Quotation> list(QuotationQuery query, Sort sort) {
        var filter = QuotationFilter.builder()
            .no(query.getNo())
            .customerId(query.getCustomerId())
            .season(query.getSeason())
            .styleNo(query.getStyleNo())
            .productName(query.getProductName())
            .status(query.getStatus())
            .build();
        return quotationRepository.query(filter, sort);
    }
}

