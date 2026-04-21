package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.converter.CustomerMarkupCoefficientConverter;
import com.motiveschina.erp.application.model.dto.CustomerMarkupCoefficientDto;
import com.motiveschina.erp.application.model.query.CustomerMarkupCoefficientQuery;
import com.motiveschina.erp.domain.customer.CustomerMarkupCoefficient;
import com.motiveschina.erp.domain.customer.CustomerMarkupCoefficientRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerMarkupCoefficientService {

    private final CustomerMarkupCoefficientRepository repository;
    private final CustomerMarkupCoefficientConverter converter;
    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public Page<CustomerMarkupCoefficientDto> query(CustomerMarkupCoefficientQuery query, Pageable pageable) {
        var spec = Specifications.query(CustomerMarkupCoefficient.class)
            .and(query.getCustomerId() != null, (r, q, b) -> b.equal(r.get(CustomerMarkupCoefficient.Fields.customer).get("id"), query.getCustomerId()))
            .and(query.getEffectiveDateFrom() != null, (r, q, b) -> b.greaterThanOrEqualTo(r.get(CustomerMarkupCoefficient.Fields.effectiveDate), query.getEffectiveDateFrom()))
            .and(query.getEffectiveDateTo() != null, (r, q, b) -> b.lessThanOrEqualTo(r.get(CustomerMarkupCoefficient.Fields.effectiveDate), query.getEffectiveDateTo()))
            .getSpec();
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<CustomerMarkupCoefficientDto> getById(Long id) {
        return repository.findById(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerMarkupCoefficientDto save(CustomerMarkupCoefficientDto dto) {
        AssertionUtils.must(dto.getCustomerId() != null, "客户不能为空");

        var entity = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(CustomerMarkupCoefficient::new);

        if (entity.isNew()) {
            var customer = customerRepository.require(dto.getCustomerId());
            entity.setCustomer(customer);
        }

        entity.setCoefficient(dto.getCoefficient());
        entity.setEffectiveDate(dto.getEffectiveDate());
        entity.setExpiryDate(dto.getExpiryDate());
        entity.setRemark(dto.getRemark());

        entity.validate();

        var overlapping = repository.findOverlappingByCustomerIdAndDateRange(
            entity.getCustomer().getId(),
            entity.getId(),
            entity.getEffectiveDate(),
            entity.getExpiryDate());
        AssertionUtils.must(CollUtil.isEmpty(overlapping), "该客户在此时间段已存在加价系数");

        repository.save(entity);
        return converter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = repository.require(id);
        repository.delete(entity);
    }
}