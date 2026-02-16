package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.application.model.dto.BulkQuotationItemDto;
import com.motiveschina.erp.application.model.query.QuotationQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationItem;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationItemRepository;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkQuotationService {

    private final CustomerRepository customerRepository;
    private final BulkQuotationRepository bulkQuotationRepository;
    private final BulkQuotationItemRepository bulkQuotationItemRepository;

    @Transactional(rollbackFor = Exception.class)
    public BulkQuotation save(BulkQuotationDto dto) {
        var quotation = Optional.ofNullable(dto.getId())
            .map(bulkQuotationRepository::require)
            .orElseGet(BulkQuotation::new);

        if (quotation.isNew()) {
            quotation.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_QUOTATION));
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
        AssertionUtils.must(quotation.getStatus() == BulkQuotationStatus.DRAFT, "报价单状态无效");
        bulkQuotationRepository.delete(quotation);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkQuotation submit(Long id) {
        var quotation = bulkQuotationRepository.require(id);
        AssertionUtils.must(CollectionUtils.isNotEmpty(quotation.getItems()), "报价单没有报价明细，无法提交");
        quotation.submit();
        bulkQuotationRepository.save(quotation);
        return quotation;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkQuotationItem> saveItems(Long quotationId, List<BulkQuotationItemDto> itemDtos) {
        var quotation = bulkQuotationRepository.require(quotationId);
        AssertionUtils.must(quotation.getStatus() == BulkQuotationStatus.DRAFT, "报价单状态无效");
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
        return bulkQuotationRepository.findAll(buildQuotationSpec(query), pageable);
    }

    @Transactional(readOnly = true)
    public List<BulkQuotation> list(QuotationQuery query, Sort sort) {
        return bulkQuotationRepository.findAll(buildQuotationSpec(query), sort);
    }

    private Specification<BulkQuotation> buildQuotationSpec(QuotationQuery query) {
        return Specifications.query(BulkQuotation.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getSeason()), (root, q, b) -> b.like(root.get("season"), "%" + query.getSeason() + "%"))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (root, q, b) -> b.equal(root.get("styleNo"), query.getStyleNo()))
            .and(StringUtils.isNotBlank(query.getProductName()), (root, q, b) -> b.like(root.get("productName"), "%" + query.getProductName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
    }
}

