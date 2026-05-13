package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.OtherFeeConverter;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.query.OtherFeeQuery;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.FeeRelationType;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeCostStatus;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.partner.ThirdCompanyRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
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
 * 其他费用服务
 * 定位：应用层业务用例
 * 职责：费用的CRUD、提交
 */
@Service
@RequiredArgsConstructor
public class OtherFeeService {

    private final OtherFeeRepository otherFeeRepository;
    private final CompanyRepository companyRepository;
    private final SupplierRepository supplierRepository;
    private final FactoryRepository factoryRepository;
    private final CustomerRepository customerRepository;
    private final ForwarderRepository forwarderRepository;
    private final ThirdCompanyRepository thirdPartyCompanyRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final OtherFeeConverter converter;

    /**
     * 分页查询费用
     * 职责：条件查询
     */
    @Transactional(readOnly = true)
    public Page<OtherFeeDto> query(OtherFeeQuery query, Pageable pageable) {
        var spec = Specifications.query(OtherFee.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(OtherFee.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getFeeType()), (root, q, b) -> b.equal(root.get(OtherFee.Fields.feeType), query.getFeeType()))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.status), query.getStatus()))
            .and(query.getPayeeType() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.payeeType), query.getPayeeType()))
            .and(query.getPayerCompanyId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.payerCompany).get("id"), query.getPayerCompanyId()))
            .and(query.getSupplierId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.supplier).get("id"), query.getSupplierId()))
            .and(query.getFactoryId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.factory).get("id"), query.getFactoryId()))
            .and(query.getCustomerId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.customer).get("id"), query.getCustomerId()))
            .and(query.getForwarderId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.forwarder).get("id"), query.getForwarderId()))
            .and(query.getThirdPartyCompanyId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.thirdPartyCompany).get("id"), query.getThirdPartyCompanyId()))
            .and(query.getUserId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.userId), query.getUserId()))
            .and(query.getDeptId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.deptId), query.getDeptId()))
            .and(query.getBulkOrderId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.bulkOrderId), query.getBulkOrderId()))
            .and(query.getOwnedCustomerId() != null, (root, q, b) -> b.equal(root.get(OtherFee.Fields.ownedCustomerId), query.getOwnedCustomerId()))
            .getSpec();
        return otherFeeRepository.findAll(spec, pageable).map(converter::toDto);
    }

    /**
     * 获取费用详情
     * 职责：单据查询
     */
    @Transactional(readOnly = true)
    public Optional<OtherFeeDto> getById(Long id) {
        return otherFeeRepository.findById(id).map(converter::toDto);
    }

    /**
     * 保存费用
     * 职责：新增或修改单据
     * 规则：已提交不可修改、金额必须>0、新增生成编号
     */
    @Transactional(rollbackFor = Exception.class)
    public OtherFeeDto save(OtherFeeDto dto) {
        // 步骤1：查找实体
        var entity = Optional.ofNullable(dto.getId())
            .map(otherFeeRepository::require)
            .orElseGet(OtherFee::new);

        // 步骤2：状态校验
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == OtherFeeStatus.DRAFT, "已提交不允许修改");

        // 步骤3：金额校验
        AssertionUtils.must(dto.getAmount() != null && dto.getAmount().compareTo(BigDecimal.ZERO) > 0, "金额必须大于0");

        // 步骤4：设置字段
        entity.setBillDate(dto.getBillDate());
        entity.setAmount(dto.getAmount());
        entity.setCurrency(dto.getCurrency());
        entity.setBulkOrderId(dto.getBulkOrderId());
        entity.setFeeRelationType(dto.getFeeRelationType());
        entity.setRemark(dto.getRemark());
        entity.setFeeType(dto.getFeeType());
        entity.setUserId(dto.getUserId());

        // 步骤：设置归属客户（根据关联类型）
        if (dto.getFeeRelationType() == FeeRelationType.BULK_ORDER && dto.getBulkOrderId() != null) {
            BulkOrder bulkOrder = bulkOrderRepository.require(dto.getBulkOrderId());
            entity.setOwnedCustomerId(bulkOrder.getCustomer() != null ? bulkOrder.getCustomer().getId() : null);
        } else if (dto.getFeeRelationType() == FeeRelationType.CUSTOMER) {
            entity.setOwnedCustomerId(dto.getOwnedCustomerId());
            entity.setBulkOrderId(null);
        } else {
            entity.setOwnedCustomerId(null);
        }

        if (dto.getUserId() != null) {
            DingUser dingUser = dingUserRepository.require(dto.getUserId());
            entity.setDeptId(dingUser.getDeptId());
            // 设置部门名称
            dingDeptRepository.findByDeptId(dingUser.getDeptId())
                .ifPresentOrElse(
                    dept -> entity.setDeptName(dept.getName()),
                    () -> entity.setDeptName(null)
                );
        } else {
            entity.setDeptId(null);
            entity.setDeptName(null);
        }

        entity.setPayeeType(dto.getPayeeType());
        entity.setPayerCompany(Optional.ofNullable(dto.getPayerCompanyId()).map(companyRepository::require).orElse(null));

        // 步骤5：设置收款方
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

        // 步骤6：生成编号
        if (entity.isNew()) {
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_OTHER_FEE_ORDER));
            entity.setStatus(OtherFeeStatus.DRAFT);
        }

        // 步骤7：保存实体
        otherFeeRepository.save(entity);
        return converter.toDto(entity);
    }

    /**
     * 删除费用
     * 职责：删除单据
     * 规则：仅DRAFT可删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = otherFeeRepository.require(id);
        AssertionUtils.must(entity.getStatus() == OtherFeeStatus.DRAFT, "已提交不允许删除");
        otherFeeRepository.delete(entity);
    }

    /**
     * 提交费用
     * 职责：状态流转
     * 规则：仅DRAFT可提交
     */
    @Transactional(rollbackFor = Exception.class)
    public OtherFeeDto submit(Long id) {
        var entity = otherFeeRepository.require(id);
        AssertionUtils.must(entity.getStatus() == OtherFeeStatus.DRAFT, "只有草稿可提交");
        entity.setStatus(OtherFeeStatus.SUBMITTED);
        entity.setCostStatus(OtherFeeCostStatus.NOT_ASSOCIATED);
        otherFeeRepository.save(entity);
        return converter.toDto(entity);
    }

}
