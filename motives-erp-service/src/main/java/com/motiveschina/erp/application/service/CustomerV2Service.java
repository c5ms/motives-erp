package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.CustomerV2Dto;
import com.motiveschina.erp.application.model.query.CustomerV2Query;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.partnerv2.CustomerV2;
import com.motiveschina.erp.domain.common.partnerv2.CustomerV2Filter;
import com.motiveschina.erp.domain.common.partnerv2.CustomerV2Repository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerV2Service {

    private final CustomerV2Repository customerV2Repository;

    @Transactional(rollbackFor = Exception.class)
    public CustomerV2 save(CustomerV2Dto dto) {
        var customer = Optional.ofNullable(dto.getId())
            .map(customerV2Repository::require)
            .orElseGet(CustomerV2::new);

        AssertionUtils.must(customerV2Repository.findByIdNotEqualAndCode(dto.getId(), dto.getCode()).isEmpty(), CustomerV2.DUPLICATED_CUSTOMER_CODE);
        AssertionUtils.must(customerV2Repository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), CustomerV2.DUPLICATED_CUSTOMER_NAME);
        AssertionUtils.must(customerV2Repository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), CustomerV2.DUPLICATED_CUSTOMER_SHORT_NAME);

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

        customerV2Repository.save(customer);
        return customer;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var customer = customerV2Repository.require(id);
        AssertionUtils.must(customer.getStatus() == PartnerStatus.DRAFT, CustomerV2.INVALID_STATUS);
        customerV2Repository.delete(customer);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerV2 enable(Long id) {
        var customer = customerV2Repository.require(id);
        customer.enable();
        customerV2Repository.save(customer);
        return customer;
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerV2 disable(Long id) {
        var customer = customerV2Repository.require(id);
        customer.disable();
        customerV2Repository.save(customer);
        return customer;
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerV2 submit(Long id) {
        var customer = customerV2Repository.require(id);
        customer.submit();
        customerV2Repository.save(customer);
        return customer;
    }

    @Transactional(readOnly = true)
    public Page<CustomerV2> query(CustomerV2Query query, Pageable pageable) {
        var filter = CustomerV2Filter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return customerV2Repository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<CustomerV2> listCustomers(CustomerV2Query query, Sort sort) {
        var filter = CustomerV2Filter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return customerV2Repository.query(filter, sort);
    }
}
