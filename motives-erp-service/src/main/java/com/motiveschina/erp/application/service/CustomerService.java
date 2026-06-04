package com.motiveschina.erp.application.service;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.CustomerConverter;
import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.query.CustomerQuery;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerConverter customerConverter;
    private final CustomerRepository customerRepository;

    @Transactional(rollbackFor = Exception.class)
    public CustomerDto save(CustomerDto dto) {
        AssertionUtils.must(customerRepository.findByIdNotEqualAndCode(dto.getId(), dto.getCode()).isEmpty(), "客户编码已存在");
        AssertionUtils.must(customerRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), "客户名称已存在");
        AssertionUtils.must(customerRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), "客户简称已存在");

        var customer = Optional.ofNullable(dto.getId()).map(customerRepository::require).orElseGet(Customer::new);

        customer.setCode(dto.getCode());
        customer.setName(dto.getName());
        customer.setNameEn(dto.getNameEn());
        customer.setShortName(dto.getShortName());
        customer.setCountry(dto.getCountry());
        customer.setAddress(dto.getAddress());
        customer.setAddressEn(dto.getAddressEn());
        customer.setPhone(dto.getPhone());
        customer.setDevelopmentChannel(dto.getDevelopmentChannel());
        customer.setDevelopmentChannelRemark(dto.getDevelopmentChannelRemark());
        customer.setIncoterms(dto.getIncoterms());
        customer.setPaymentMethod(dto.getPaymentMethod());
        customer.setCreditDays(dto.getCreditDays());
        customer.setSettlementCurrency(dto.getSettlementCurrency());
        customer.setBank(dto.getBank());
        customer.setBankAddress(dto.getBankAddress());
        customer.setBankAccount(dto.getBankAccount());
        customer.setSwiftCode(dto.getSwiftCode());
        customer.setHasOwnBrand(dto.getHasOwnBrand());
        customer.setOwnBrands(dto.getOwnBrands());
        customer.setCompanyType(dto.getCompanyType());
        customer.setInspectionRequirement(dto.getInspectionRequirement());
        customer.setAuditRequirement(dto.getAuditRequirement());
        customer.setAuditRequirementDetail(dto.getAuditRequirementDetail());
        customer.setContactName(dto.getContactName());
        customer.setContactPhone(dto.getContactPhone());
        customer.setContactEmail(dto.getContactEmail());
        customer.setIsInsured(dto.getIsInsured());
        customer.setInsuranceBuyerCode(dto.getInsuranceBuyerCode());
        customer.setInsuranceRatio(dto.getInsuranceRatio());
        customer.setInsuranceLimit(dto.getInsuranceLimit());
        customer.setRemark(dto.getRemark());

        if (customer.isNew()) {
            customer.setStatus(PartnerStatus.DRAFT);
        }
        customerRepository.save(customer);

        return customerConverter.toDto(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var customer = customerRepository.require(id);
        AssertionUtils.must(customer.getStatus() == PartnerStatus.DRAFT, "只有草稿状态可删除");
        customerRepository.delete(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerDto submit(Long id) {
        var customer = customerRepository.require(id);
        customer.submit();
        customerRepository.save(customer);
        return customerConverter.toDto(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerDto enable(Long id) {
        var customer = customerRepository.require(id);
        customer.enable();
        customerRepository.save(customer);
        return customerConverter.toDto(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerDto disable(Long id) {
        var customer = customerRepository.require(id);
        customer.disable();
        customerRepository.save(customer);
        return customerConverter.toDto(customer);
    }

    @Transactional(readOnly = true)
    public Optional<CustomerDto> getById(Long id) {
        return customerRepository.findById(id).map(customerConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<CustomerDto> query(CustomerQuery query, Pageable pageable) {
        var spec = Specifications.query(Customer.class)
            .and(StrUtil.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(Customer.Fields.name), "%" + query.getName() + "%"))
            .and(StrUtil.isNotBlank(query.getCode()), (root, q, b) -> b.like(root.get(Customer.Fields.code), "%" + query.getCode() + "%"))
            .and(StrUtil.isNotBlank(query.getShortName()), (root, q, b) -> b.like(root.get(Customer.Fields.shortName), "%" + query.getShortName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(Customer.Fields.status), query.getStatus()))
            .getSpec();
        return customerRepository.findAll(spec, pageable).map(customerConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<CustomerDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(Customer.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(Customer.Fields.name), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Customer.Fields.shortName), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Customer.Fields.code), "%" + keyword + "%")
            )).getSpec();
        return customerRepository.findAll(spec, pageable).map(customerConverter::toDto);
    }

}
