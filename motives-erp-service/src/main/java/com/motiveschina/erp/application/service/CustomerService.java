package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.query.CustomerQuery;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional(rollbackFor = Exception.class)
    public Customer save(CustomerDto dto) {
        var customer = Optional.ofNullable(dto.getId())
            .map(customerRepository::require)
            .orElseGet(Customer::new);

        AssertionUtils.must(customerRepository.findByIdNotEqualAndCode(dto.getId(), dto.getCode()).isEmpty(), "客户编码已存在");
        AssertionUtils.must(customerRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), "客户名称已存在");
        AssertionUtils.must(customerRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), "客户简称已存在");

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

        return customerRepository.save(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var customer = customerRepository.require(id);
        AssertionUtils.must(customer.getStatus() == PartnerStatus.DRAFT, "只有草稿状态可删除");
        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public Page<Customer> query(CustomerQuery query, Pageable pageable) {
        return customerRepository.findAll(buildCustomerSpec(query), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Customer> queryCustomers(CustomerQuery query, Pageable pageable) {
        return query(query, pageable);
    }

    @Transactional(readOnly = true)
    public List<Customer> listCustomers(CustomerQuery query, Sort sort) {
        return customerRepository.findAll(buildCustomerSpec(query), sort);
    }

    private org.springframework.data.jpa.domain.Specification<Customer> buildCustomerSpec(CustomerQuery query) {
        return Specifications.query(Customer.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getShortName()), (root, q, b) -> b.like(root.get("shortName"), "%" + query.getShortName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
    }

    @Transactional(readOnly = true)
    public Page<Customer> search(String keyword, Pageable pageable) {
        Specifications<Customer> spec = Specifications.query(Customer.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(Customer.Fields.name), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Customer.Fields.shortName), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Customer.Fields.code), "%" + keyword + "%")
            ));
        return customerRepository.findAll(spec.getSpec(), pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public Customer submit(Long id) {
        var customer = customerRepository.require(id);
        customer.submit();
        return customerRepository.save(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public Customer enable(Long id) {
        var customer = customerRepository.require(id);
        customer.enable();
        return customerRepository.save(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public Customer disable(Long id) {
        var customer = customerRepository.require(id);
        customer.disable();
        return customerRepository.save(customer);
    }
}
