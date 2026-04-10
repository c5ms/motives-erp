package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialTestRequestConverter;
import com.motiveschina.erp.application.model.dto.MaterialTestRequestDto;
import com.motiveschina.erp.application.model.query.MaterialTestRequestQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.testing.MaterialTestRequest;
import com.motiveschina.erp.domain.material.testing.MaterialTestRequestRepository;
import com.motiveschina.erp.domain.material.testing.MaterialTestRequestStatus;
import com.motiveschina.erp.domain.material.testing.MaterialTestType;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ThirdCompanyRepository;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialTestRequestService {

    private final MaterialTestRequestRepository repository;
    private final MaterialTestRequestConverter converter;
    private final ThirdCompanyRepository thirdCompanyRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialRepository materialRepository;
    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public Page<MaterialTestRequestDto> query(MaterialTestRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialTestRequest.class)
            .and(Objects.nonNull(query.getTestType()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.testType), query.getTestType()))
            .and(Objects.nonNull(query.getTestCategory()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.testCategory), query.getTestCategory()))
            .and(Objects.nonNull(query.getTestNature()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.testNature), query.getTestNature()))
            .and(Objects.nonNull(query.getFeeBearer()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.feeBearer), query.getFeeBearer()))
            .and(Objects.nonNull(query.getTestOrgId()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.testOrg).get(AbstractDomainRoot.Fields.id), query.getTestOrgId()))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.bulkOrder).get(AbstractDomainRoot.Fields.id), query.getBulkOrderId()))
            .and(Objects.nonNull(query.getMaterialId()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.material).get(AbstractDomainRoot.Fields.id), query.getMaterialId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.customer).get(AbstractDomainRoot.Fields.id), query.getCustomerId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getIsUrgent()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.isUrgent), query.getIsUrgent()))
            .and(Objects.nonNull(query.getIsSettled()), (root, q, builder) -> builder.equal(root.get(MaterialTestRequest.Fields.isSettled), query.getIsSettled()))
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, builder) -> builder.like(root.get(MaterialTestRequest.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .getSpec();
        return repository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public Page<MaterialTestRequestDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(MaterialTestRequest.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(MaterialTestRequest.Fields.no).as(String.class), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(MaterialTestRequest.Fields.testItem), "%" + keyword + "%")
            )).getSpec();
        return repository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialTestRequestDto> getById(Long id) {
        return repository.findById(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTestRequestDto save(MaterialTestRequestDto dto) {
        var request = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(MaterialTestRequest::new);

        request.setTestType(dto.getTestType());
        request.setTestCategory(dto.getTestCategory());
        request.setTestNature(dto.getTestNature());
        request.setTestItem(dto.getTestItem());
        request.setIsUrgent(dto.getIsUrgent());
        request.setFeeBearer(dto.getFeeBearer());
        request.setRemark(dto.getRemark());

        if (dto.getTestOrgId() != null) {
            request.setTestOrg(thirdCompanyRepository.require(dto.getTestOrgId()));
        }
        if (dto.getBulkOrderId() != null) {
            request.setBulkOrder(bulkOrderRepository.require(dto.getBulkOrderId()));
        }
        if (dto.getMaterialId() != null) {
            request.setMaterial(materialRepository.require(dto.getMaterialId()));
        }
        if (dto.getCustomerId() != null) {
            request.setCustomer(customerRepository.require(dto.getCustomerId()));
        }

        if (request.isNew()) {
            request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_TEST_REQUEST));

            validateTypeAssociation(request);
        }

        repository.save(request);
        return converter.toDto(request);
    }

    private void validateTypeAssociation(MaterialTestRequest request) {
        if (request.getTestType() == MaterialTestType.GARMENT) {
            AssertionUtils.must(request.getBulkOrder() != null, "成衣测试必须关联大货订单");
            AssertionUtils.must(request.getMaterial() == null, "成衣测试不能关联物料");
        }
        if (request.getTestType() == MaterialTestType.FABRIC || request.getTestType() == MaterialTestType.ACCESSORY) {
            AssertionUtils.must(request.getMaterial() != null, "面料/辅料测试必须关联物料");
            AssertionUtils.must(request.getBulkOrder() == null, "面料/辅料测试不能关联大货订单");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var request = repository.require(id);
        AssertionUtils.must(
            request.getStatus() == MaterialTestRequestStatus.DRAFT 
            || request.getStatus() == MaterialTestRequestStatus.REVOKED,
            "只有草稿或撤销状态可删除");
        repository.delete(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTestRequestDto submit(Long id) {
        var request = repository.require(id);
        AssertionUtils.must(StringUtils.isNotBlank(request.getTestItem()), "测试项不能为空");
        AssertionUtils.must(request.getTestOrg() != null, "测试机构不能为空");
        AssertionUtils.must(request.getFeeBearer() != null, "费用承担方不能为空");
        request.submit();
        repository.save(request);
        return converter.toDto(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTestRequestDto start(Long id) {
        var request = repository.require(id);
        request.start();
        repository.save(request);
        return converter.toDto(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTestRequestDto complete(Long id, String reportNo, LocalDate reportDate) {
        var request = repository.require(id);
        request.complete(reportNo, reportDate);
        repository.save(request);
        return converter.toDto(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTestRequestDto settle(Long id, BigDecimal settlementAmount) {
        var request = repository.require(id);
        request.settle(settlementAmount);
        repository.save(request);
        return converter.toDto(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTestRequestDto revoke(Long id) {
        var request = repository.require(id);
        request.revoke();
        repository.save(request);
        return converter.toDto(request);
    }
}