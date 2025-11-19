package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.CustomerContactDto;
import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.query.CustomerQuery;
import com.motiveschina.erp.domain.common.clause.ClauseStatus;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.CustomerContact;
import com.motiveschina.erp.domain.common.partner.CustomerFilter;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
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
        //检查客户编码的唯一性
        if(dto.getId()==null) {
            AssertionUtils.must(customerRepository.queryOne(
                CustomerFilter.builder()
                    .customerCode(dto.getCustomerCode())
                    .build()).isEmpty(), Customer.INVALID_CUSTOMER_CODE);
        }
        customer.setCustomerCode(dto.getCustomerCode());
        customer.setDevelopmentDate(dto.getDevelopmentDate());
        customer.setCustomerName(dto.getCustomerName());
        customer.setCustomerNameEn(dto.getCustomerNameEn());
        customer.setShortName(dto.getShortName());
        customer.setRegionId(dto.getRegionId());
        customer.setRegionName(dto.getRegionName());
        customer.setAddress(dto.getAddress());
        customer.setAddressEn(dto.getAddressEn());
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());
        customer.setEstablishmentDate(dto.getEstablishmentDate());
        customer.setRemark(dto.getRemark());
        customer.setPaymentMethod(dto.getPaymentMethod());
        customer.setAccountPeriod(dto.getAccountPeriod());
        customer.setPaymentTerm(dto.getPaymentTerm());
        customer.setBankName(dto.getBankName());
        customer.setAccountNumber(dto.getAccountNumber());
        customer.setSwiftCode(dto.getSwiftCode());
        customer.setBankAddress(dto.getBankAddress());
        customer.setIsInsured(dto.getIsInsured());
        customer.setInsuranceBuyerCode(dto.getInsuranceBuyerCode());
        customer.setInsuranceRatio(dto.getInsuranceRatio());
        customer.setInsuranceLimit(dto.getInsuranceLimit());
        customer.setStatus(Optional.ofNullable(dto.getStatus()).orElse(BizDictStatus.DRAFT));
        customer.setDisableTime(dto.getDisableTime());

        syncContacts(customer, dto.getContacts());

        return customerRepository.save(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var customer = customerRepository.require(id);
        customer.checkStatus();
        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public Page<Customer> query(CustomerQuery query, Pageable pageable) {
        var filter = CustomerFilter.builder()
            .customerCode(query.getCustomerCode())
            .customerName(query.getCustomerName())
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
            .customerCode(query.getCustomerCode())
            .customerName(query.getCustomerName())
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
        customer.setStatus(BizDictStatus.ENABLED);
        return customerRepository.save(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public Customer toggleStatus(Long id) {
        var customer = customerRepository.require(id);
        if (customer.getStatus() == BizDictStatus.ENABLED) {
            customer.disable();
        } else if (customer.getStatus() == BizDictStatus.DISABLED) {
            customer.enable();
        }
        return customerRepository.save(customer);
    }

    private void syncContacts(Customer customer, List<CustomerContactDto> contactDtos) {
        if (customer.getContacts() == null) {
            customer.setContacts(new ArrayList<>());
        }
        customer.getContacts().clear();
        if (CollectionUtils.isEmpty(contactDtos)) {
            return;
        }
        contactDtos.forEach(contactDto -> {
            var contact = new CustomerContact();
            contact.setId(contactDto.getId());
            contact.setContactName(contactDto.getContactName());
            contact.setContactPhone(contactDto.getContactPhone());
            contact.setContactFax(contactDto.getContactFax());
            contact.setContactEmail(contactDto.getContactEmail());
            contact.setCustomer(customer);
            customer.getContacts().add(contact);
        });
    }
}


