package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.OtherFeeBillConverter;
import com.motiveschina.erp.application.model.dto.OtherFeeBillDto;
import com.motiveschina.erp.application.model.query.OtherFeeBillQuery;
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

/**
 * 其他费用单据业务服务
 * 
 * 提供其他费用单据的 CRUD、提交等业务操作。
 * 
 * 业务规则：
 * - 金额必须大于 0
 * - 草稿状态可修改、删除，已提交状态不可修改、删除
 * - 收款方类型决定收款方字段（SUPPLIER→供应商, FACTORY→加工厂等）
 */
@Service
@RequiredArgsConstructor
public class OtherFeeBillService {

    private final OtherFeeBillRepository otherFeeBillRepository;
    private final CompanyRepository companyRepository;
    private final SupplierRepository supplierRepository;
    private final FactoryRepository factoryRepository;
    private final CustomerRepository customerRepository;
    private final ForwarderRepository forwarderRepository;
    private final ThirdCompanyRepository thirdPartyCompanyRepository;
    private final DingUserRepository dingUserRepository;
    private final OtherFeeBillConverter converter;

    @Transactional(readOnly = true)
    public Page<OtherFeeBillDto> query(OtherFeeBillQuery query, Pageable pageable) {
        var spec = Specifications.query(OtherFeeBill.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(OtherFeeBill.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getFeeType()), (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.feeType), query.getFeeType()))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.status), query.getStatus()))
            .and(query.getPayeeType() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.payeeType), query.getPayeeType()))
            .and(query.getPayerCompanyId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.payerCompany).get("id"), query.getPayerCompanyId()))
            .and(query.getSupplierId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.supplier).get("id"), query.getSupplierId()))
            .and(query.getFactoryId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.factory).get("id"), query.getFactoryId()))
            .and(query.getCustomerId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.customer).get("id"), query.getCustomerId()))
            .and(query.getForwarderId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.forwarder).get("id"), query.getForwarderId()))
            .and(query.getThirdPartyCompanyId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.thirdPartyCompany).get("id"), query.getThirdPartyCompanyId()))
            .and(query.getUserId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.userId), query.getUserId()))
            .and(query.getDeptId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.deptId), query.getDeptId()))
            .and(query.getBulkOrderId() != null, (root, q, b) -> b.equal(root.get(OtherFeeBill.Fields.bulkOrderId), query.getBulkOrderId()))
            .getSpec();
        return otherFeeBillRepository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<OtherFeeBillDto> getById(Long id) {
        return otherFeeBillRepository.findById(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public OtherFeeBillDto save(OtherFeeBillDto dto) {
        var entity = Optional.ofNullable(dto.getId())
            .map(otherFeeBillRepository::require)
            .orElseGet(OtherFeeBill::new);

        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == OtherFeeBillStatus.DRAFT, "已提交不允许修改");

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
        entity.setPayeeType(dto.getPayeeType());
        entity.setPayerCompany(Optional.ofNullable(dto.getPayerCompanyId()).map(companyRepository::require).orElse(null));
        
        entity.setSupplier(null);
        entity.setFactory(null);
        entity.setCustomer(null);
        entity.setForwarder(null);
        entity.setThirdPartyCompany(null);
        
        if (dto.getPayeeType() != null) {
            switch (dto.getPayeeType()) {
                case SUPPLIER -> entity.setSupplier(Optional.ofNullable(dto.getSupplierId()).map(supplierRepository::require).orElse(null));
                case FACTORY -> entity.setFactory(Optional.ofNullable(dto.getFactoryId()).map(factoryRepository::require).orElse(null));
                case CUSTOMER -> entity.setCustomer(Optional.ofNullable(dto.getCustomerId()).map(customerRepository::require).orElse(null));
                case FORWARDER -> entity.setForwarder(Optional.ofNullable(dto.getForwarderId()).map(forwarderRepository::require).orElse(null));
                case THIRD_COMPANY -> entity.setThirdPartyCompany(Optional.ofNullable(dto.getThirdPartyCompanyId()).map(thirdPartyCompanyRepository::require).orElse(null));
            }
        }
        if (entity.isNew()) {
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BILL_FEE_ORDER));
            entity.setStatus(OtherFeeBillStatus.DRAFT);
        }
        otherFeeBillRepository.save(entity);
        return converter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = otherFeeBillRepository.require(id);
        AssertionUtils.must(entity.getStatus() == OtherFeeBillStatus.DRAFT, "已提交不允许删除");
        otherFeeBillRepository.delete(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public OtherFeeBillDto submit(Long id) {
        var entity = otherFeeBillRepository.require(id);
        AssertionUtils.must(entity.getStatus() == OtherFeeBillStatus.DRAFT, "只有草稿可提交");
        entity.setStatus(OtherFeeBillStatus.SUBMITTED);
        otherFeeBillRepository.save(entity);
        return converter.toDto(entity);
    }
}

