package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.converter.ProfitRateConverter;
import com.motiveschina.erp.application.model.dto.ProfitRateDto;
import com.motiveschina.erp.application.model.query.ProfitRateQuery;
import com.motiveschina.erp.domain.sys.profit.ProfitRate;
import com.motiveschina.erp.domain.sys.profit.ProfitRateBizType;
import com.motiveschina.erp.domain.sys.profit.ProfitRateRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 利润率配置服务
 * <p>
 * 职责：管理利润率配置的业务用例
 * </p>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>规则：同一客户+业务类型时间段不可重叠</li>
 *   <li>规则：利润率范围 0%~99%</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class ProfitRateService {

    private final ProfitRateRepository repository;
    private final ProfitRateConverter converter;
    private final CustomerRepository customerRepository;
    private final DingDeptRepository dingDeptRepository;

    @Transactional(readOnly = true)
    public Page<ProfitRateDto> query(ProfitRateQuery query, Pageable pageable) {
        var spec = Specifications.query(ProfitRate.class)
            .and(query.getCustomerId() != null, (r, q, b) -> b.equal(r.get(ProfitRate.Fields.customer).get("id"), query.getCustomerId()))
            .and(query.getDepartmentId() != null, (r, q, b) -> b.equal(r.get(ProfitRate.Fields.department).get("id"), query.getDepartmentId()))
            .and(query.getBizType() != null, (r, q, b) -> b.equal(r.get(ProfitRate.Fields.bizType), ProfitRateBizType.valueOf(query.getBizType())))
            .and(query.getEffectiveDateFrom() != null, (r, q, b) -> b.greaterThanOrEqualTo(r.get(ProfitRate.Fields.effectiveDate), query.getEffectiveDateFrom()))
            .and(query.getEffectiveDateTo() != null, (r, q, b) -> b.lessThanOrEqualTo(r.get(ProfitRate.Fields.effectiveDate), query.getEffectiveDateTo()))
            .getSpec();
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ProfitRateDto> getById(Long id) {
        return repository.findById(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProfitRateDto save(ProfitRateDto dto) {
        AssertionUtils.must(dto.getCustomerId() != null, "客户不能为空");
        AssertionUtils.must(dto.getBizType() != null, "业务类型不能为空");

        var entity = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(ProfitRate::new);

        if (entity.isNew()) {
            var customer = customerRepository.require(dto.getCustomerId());
            entity.setCustomer(customer);
        }

        if (dto.getDepartmentId() != null) {
            var department = dingDeptRepository.findById(dto.getDepartmentId()).orElse(null);
            entity.setDepartment(department);
        } else {
            entity.setDepartment(null);
        }

        entity.setBizType(ProfitRateBizType.valueOf(dto.getBizType()));
        entity.setProfitRate(dto.getProfitRate());
        entity.setEffectiveDate(dto.getEffectiveDate());
        entity.setExpiryDate(dto.getExpiryDate());
        entity.setRemark(dto.getRemark());

        entity.validate();

        var overlapping = repository.findOverlappingByCustomerIdAndBizTypeAndDateRange(
            entity.getCustomer().getId(),
            entity.getBizType(),
            entity.getId(),
            entity.getEffectiveDate(),
            entity.getExpiryDate());
        AssertionUtils.must(CollUtil.isEmpty(overlapping), "该客户在此业务类型时间段已存在利润率配置");

        repository.save(entity);
        return converter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = repository.require(id);
        repository.delete(entity);
    }
}
