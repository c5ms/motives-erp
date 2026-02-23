package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkQuotationConverter;
import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.application.model.query.BulkQuotationQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkQuotationService {

    private final CustomerRepository customerRepository;
    private final BulkQuotationRepository quotationRepository;
    private final BulkQuotationConverter quotationConverter;

    @Transactional(rollbackFor = Exception.class)
    public BulkQuotationDto save(BulkQuotationDto dto) {
        var entity = Optional.ofNullable(dto.getId()).map(quotationRepository::require).orElseGet(BulkQuotation::new);
        if (entity.isNew()) {
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_QUOTATION));
            entity.setStatus(BulkQuotationStatus.DRAFT);
        }
        entity.setCustomer(customerRepository.require(dto.getCustomerId()));
        entity.setSeason(dto.getSeason());
        entity.setStyleNo(dto.getStyleNo());
        entity.setProductName(dto.getProductName());
        entity.setAttachment(dto.getAttachment());
        entity.setRemark(dto.getRemark());
        entity.setQuotationRound(dto.getQuotationRound());
        entity.setColor(dto.getColor());
        entity.setQty(dto.getQty());
        entity.setUnitCost(dto.getUnitCost());
        entity.setUnitPrice(dto.getUnitPrice());
        entity.setCurrency(dto.getCurrency());
        entity.setIsReturn(dto.getIsReturn());
        entity.setIncoterms(dto.getIncoterms());
        entity.calculateGp();

        return quotationConverter.toDto(quotationRepository.save(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = quotationRepository.require(id);
        AssertionUtils.must(entity.getStatus() == BulkQuotationStatus.DRAFT, "只有草稿可删除");
        quotationRepository.delete(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkQuotationDto submit(Long id) {
        var entity = quotationRepository.require(id);
        AssertionUtils.must(entity.getStatus() == BulkQuotationStatus.DRAFT, "只有草稿可提交");
        entity.submit();
        return quotationConverter.toDto(quotationRepository.save(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkQuotationDto revoke(Long id) {
        var entity = quotationRepository.require(id);
        AssertionUtils.must(entity.getStatus() == BulkQuotationStatus.EFFECTIVE, "只有已生效可撤销");
        entity.setStatus(BulkQuotationStatus.DRAFT);
        return quotationConverter.toDto(quotationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Optional<BulkQuotationDto> getById(Long id) {
        return quotationRepository.findById(id).map(quotationConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<BulkQuotationDto> search(String keyword, Long customerId, Pageable pageable) {
        var spec = Specifications.query(BulkQuotation.class)
            .and((r, q, b) -> b.equal(r.get(BulkQuotation.Fields.status), BulkQuotationStatus.EFFECTIVE))
            .and(Objects.nonNull(customerId), (r, q, b) -> b.equal(r.get(BulkQuotation.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(keyword), (r, q, b) -> b.like(r.get(BulkQuotation.Fields.no).as(String.class), "%" + keyword + "%"))
            .getSpec();
        return quotationRepository.findAll(spec, pageable).map(quotationConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<BulkQuotationDto> query(BulkQuotationQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkQuotation.class)
            .and(StringUtils.isNotBlank(query.getNo()), (r, q, b) -> b.like(r.get("no").as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (r, q, b) -> b.equal(r.get("customer").get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getSeason()), (r, q, b) -> b.like(r.get(BulkQuotation.Fields.season), "%" + query.getSeason() + "%"))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (r, q, b) -> b.like(r.get(BulkQuotation.Fields.styleNo), "%" + query.getStyleNo() + "%"))
            .and(StringUtils.isNotBlank(query.getProductName()), (r, q, b) -> b.like(r.get(BulkQuotation.Fields.productName), "%" + query.getProductName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get(BulkQuotation.Fields.status), query.getStatus()))
            .getSpec();
        return quotationRepository.findAll(spec, pageable).map(quotationConverter::toDto);
    }
}
