package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BillFeeConverter;
import com.motiveschina.erp.application.model.dto.BillFeeDto;
import com.motiveschina.erp.application.model.query.BillFeeQuery;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.PayeeType;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.partner.ThirdCompanyRepository;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BillFeeService {

    private final BillFeeRepository billFeeRepository;
    private final CompanyRepository companyRepository;
    private final SupplierRepository supplierRepository;
    private final FactoryRepository factoryRepository;
    private final CustomerRepository customerRepository;
    private final ForwarderRepository forwarderRepository;
    private final ThirdCompanyRepository thirdCompanyRepository;
    private final DingUserRepository dingUserRepository;
    private final BillFeeConverter converter;

    @Transactional(readOnly = true)
    public Page<BillFeeDto> query(BillFeeQuery query, Pageable pageable) {
        var spec = Specifications.query(BillFee.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(BillFee.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(query.getCompanyId() != null, (root, q, b) -> b.equal(root.get(BillFee.Fields.company).get("id"), query.getCompanyId()))
            .and(query.getSupplierId() != null, (root, q, b) -> b.equal(root.get(BillFee.Fields.supplier).get("id"), query.getSupplierId()))
            .and(query.getUserId() != null, (root, q, b) -> b.equal(root.get(BillFee.Fields.userId), query.getUserId()))
            .and(query.getDeptId() != null, (root, q, b) -> b.equal(root.get(BillFee.Fields.deptId), query.getDeptId()))
            .and(query.getBulkOrderId() != null, (root, q, b) -> b.equal(root.get(BillFee.Fields.bulkOrderId), query.getBulkOrderId()))
            .getSpec();
        return billFeeRepository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<BillFeeDto> getById(Long id) {
        return billFeeRepository.findById(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public BillFeeDto save(BillFeeDto dto) {
        var entity = Optional.ofNullable(dto.getId())
            .map(billFeeRepository::require)
            .orElseGet(BillFee::new);

        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == BillFeeStatus.DRAFT, "已提交不允许修改");

        entity.setBillDate(dto.getBillDate());
        AssertionUtils.must(dto.getAmount() != null && dto.getAmount().compareTo(BigDecimal.ZERO) > 0, "金额必须大于0");
        entity.setAmount(dto.getAmount());
        entity.setCurrency(dto.getCurrency());
        entity.setBulkOrderId(dto.getBulkOrderId());
        entity.setRemark(dto.getRemark());
        entity.setFeeType(dto.getFeeType());
        entity.setUserId(dto.getUserId());

        // 根据用户ID反查部门ID
        if (dto.getUserId() != null) {
            DingUser dingUser = dingUserRepository.require(dto.getUserId());
            entity.setDeptId(dingUser.getDeptId());
        } else {
            entity.setDeptId(null);
        }
        entity.setPayerType(BillFeePayerType.SELF_COMPANY);
        entity.setPayeeType(dto.getPayeeType());
        entity.setCompany(Optional.ofNullable(dto.getCompanyId()).map(companyRepository::require).orElse(null));
        
        entity.setSupplier(null);
        entity.setFactory(null);
        entity.setCustomer(null);
        entity.setForwarder(null);
        entity.setThirdCompany(null);
        
        if (dto.getPayeeType() != null) {
            switch (dto.getPayeeType()) {
                case SUPPLIER -> entity.setSupplier(Optional.ofNullable(dto.getSupplierId()).map(supplierRepository::require).orElse(null));
                case FACTORY -> entity.setFactory(Optional.ofNullable(dto.getFactoryId()).map(factoryRepository::require).orElse(null));
                case CUSTOMER -> entity.setCustomer(Optional.ofNullable(dto.getCustomerId()).map(customerRepository::require).orElse(null));
                case FORWARDER -> entity.setForwarder(Optional.ofNullable(dto.getForwarderId()).map(forwarderRepository::require).orElse(null));
                case THIRD_COMPANY -> entity.setThirdCompany(Optional.ofNullable(dto.getThirdCompanyId()).map(thirdCompanyRepository::require).orElse(null));
            }
        }
        if (entity.isNew()) {
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BILL_FEE_ORDER));
            entity.setStatus(BillFeeStatus.DRAFT);
        }
        billFeeRepository.save(entity);
        return converter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = billFeeRepository.require(id);
        AssertionUtils.must(entity.getStatus() == BillFeeStatus.DRAFT, "已提交不允许删除");
        billFeeRepository.delete(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public BillFeeDto submit(Long id) {
        var entity = billFeeRepository.require(id);
        AssertionUtils.must(entity.getStatus() == BillFeeStatus.DRAFT, "只有草稿可提交");
        entity.setStatus(BillFeeStatus.SUBMITTED);
        billFeeRepository.save(entity);
        return converter.toDto(entity);
    }
}

