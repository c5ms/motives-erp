package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.query.CustomerQuery;
import com.motiveschina.erp.domain.common.partner.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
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

        AssertionUtils.must(customerRepository.findByIdNotEqualAndCode(dto.getId(), dto.getCode()).isEmpty(), Customer.DUPLICATED_CUSTOMER_CODE);
        AssertionUtils.must(customerRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), Customer.DUPLICATED_CUSTOMER_NAME);
        AssertionUtils.must(customerRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), Customer.DUPLICATED_CUSTOMER_SHORT_NAME);

        // 基础信息
        customer.setCode(dto.getCode());
        customer.setName(dto.getName());
        customer.setNameEn(dto.getNameEn());
        customer.setShortName(dto.getShortName());
        customer.setCountry(dto.getCountry());

        // 联系信息
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());

        // 地址信息
        customer.setAddress(dto.getAddress());
        customer.setAddressEn(dto.getAddressEn());

        // 公司信息
        customer.setDevelopmentDate(dto.getDevelopmentDate());
        customer.setEstablishmentDate(dto.getEstablishmentDate());

        // 财务信息
        customer.setPaymentMethod(dto.getPaymentMethod());
        customer.setAccountPeriod(dto.getAccountPeriod());
        customer.setPaymentTerm(dto.getPaymentTerm());
        customer.setBankName(dto.getBankName());
        customer.setBankAddress(dto.getBankAddress());
        customer.setAccountNumber(dto.getAccountNumber());
        customer.setSwiftCode(dto.getSwiftCode());

        // 保险信息
        customer.setIsInsured(dto.getIsInsured());
        customer.setInsuranceBuyerCode(dto.getInsuranceBuyerCode());
        customer.setInsuranceRatio(dto.getInsuranceRatio());
        customer.setInsuranceLimit(dto.getInsuranceLimit());

        // 状态信息
        customer.setStatus(Optional.ofNullable(dto.getStatus()).orElse(PartnerStatus.DRAFT));
        customer.setDisableTime(dto.getDisableTime());

        // 备注
        customer.setRemark(dto.getRemark());

        if (customer.isNew()) {
            customer.setStatus(PartnerStatus.DRAFT);
        }

        customer.setContacts(Optional.ofNullable(dto.getContacts()).orElseGet(Collections::emptyList).stream().map(contactDto -> {
            var contact = customer.findContact(contactDto.getId()).orElseGet(CustomerContact::new);

            contact.setContactName(contactDto.getContactName());
            contact.setContactPhone(contactDto.getContactPhone());
            contact.setContactFax(contactDto.getContactFax());
            contact.setContactEmail(contactDto.getContactEmail());
            contact.setRemark(contactDto.getRemark());

            return contact;
        }).toList());

        return customerRepository.save(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var customer = customerRepository.require(id);
        AssertionUtils.must(customer.getStatus() == PartnerStatus.DRAFT, Customer.INVALID_STATUS);
        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public Page<Customer> query(CustomerQuery query, Pageable pageable) {
        var filter = CustomerFilter.builder()
            .code(query.getCode())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return customerRepository.query(filter, pageable);
    }

    /**
     * 分页查询封装，方便与参考项目保持方法命名一致
     */
    @Transactional(readOnly = true)
    public Page<Customer> queryCustomers(CustomerQuery query, Pageable pageable) {
        return query(query, pageable);
    }

    /**
     * 列表查询（不分页），支持排序
     */
    @Transactional(readOnly = true)
    public List<Customer> listCustomers(CustomerQuery query, Sort sort) {
        var filter = CustomerFilter.builder()
            .code(query.getCode())
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return customerRepository.query(filter, sort);
    }

    /**
     * 提交：将客户从草稿状态提交为启用状态
     */
    @Transactional(rollbackFor = Exception.class)
    public Customer submit(Long id) {
        var customer = customerRepository.require(id);
        customer.setStatus(PartnerStatus.ENABLED);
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


