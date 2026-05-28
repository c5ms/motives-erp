package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.PurchaseSampleApplicationConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.PurchaseSampleApplicationDto;
import com.motiveschina.erp.application.model.dto.PurchaseSampleDetailDto;
import com.motiveschina.erp.application.model.query.PurchaseSampleApplicationQuery;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplication;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationRepository;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationStatus;
import com.motiveschina.erp.domain.purchase.PurchaseSampleDetail;
import com.motiveschina.erp.domain.purchase.SettlementMethod;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseSampleApplicationService {

    private final PurchaseSampleApplicationRepository repository;
    private final PurchaseSampleApplicationConverter converter;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSampleApplicationDto create(PurchaseSampleApplicationDto dto) {
        PurchaseSampleApplication entity = new PurchaseSampleApplication();
        entity.setNo(ServiceUtils.nextNo("DFY"));
        entity.setStatus(PurchaseSampleApplicationStatus.DRAFT);
        copyDtoToEntity(dto, entity);
        repository.save(entity);
        return converter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSampleApplicationDto save(PurchaseSampleApplicationDto dto) {
        var entity = repository.require(dto.getId());
        AssertionUtils.must(entity.canEdit(), "只有草稿可编辑");
        copyDtoToEntity(dto, entity);
        repository.save(entity);
        return getById(dto.getId()).orElse(null);
    }

    @Transactional(readOnly = true)
    public Optional<PurchaseSampleApplicationDto> getById(Long id) {
        return repository.findByIdWithDetails(id).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<PurchaseSampleApplicationDto> query(PurchaseSampleApplicationQuery query, Pageable pageable) {
        var spec = Specifications.query(PurchaseSampleApplication.class)
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(PurchaseSampleApplication.Fields.no), query.getNo()))
            .and(StrUtil.isNotBlank(query.getKeyword()),
                (root, q, b) -> b.like(root.get(PurchaseSampleApplication.Fields.no).as(String.class), "%" + query.getKeyword() + "%"))
            .and(Objects.nonNull(query.getSampleCategory()),
                (root, q, b) -> b.equal(root.get(PurchaseSampleApplication.Fields.sampleCategory), query.getSampleCategory()))
            .and(Objects.nonNull(query.getApplicationCategory()),
                (root, q, b) -> b.equal(root.get(PurchaseSampleApplication.Fields.applicationCategory), query.getApplicationCategory()))
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(PurchaseSampleApplication.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getCustomerId()),
                (root, q, b) -> b.equal(root.get(PurchaseSampleApplication.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get(PurchaseSampleApplication.Fields.supplier).get("id"), query.getSupplierId()))
            .getSpec();
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSampleApplicationDto submit(Long id) {
        var entity = repository.require(id);
        AssertionUtils.must(entity.canEdit(), "只有草稿可提交");

        // 1. 校验业务规则
        validateForSubmit(entity);

        // 2. 提交审批
        entity.submit();
        repository.save(entity);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSampleApplicationDto approve(Long id) {
        var entity = repository.require(id);
        entity.approve();
        repository.save(entity);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSampleApplicationDto reject(Long id) {
        var entity = repository.require(id);
        entity.reject();
        repository.save(entity);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSampleApplicationDto revoke(Long id) {
        var entity = repository.require(id);
        entity.revoke();
        repository.save(entity);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSampleApplicationDto purchaseConfirm(Long id) {
        var entity = repository.require(id);
        // 规则：采购确认时供应商必须填写
        AssertionUtils.must(entity.getSupplier() != null, "采购确认时供应商必须填写");
        entity.purchaseConfirm();
        repository.save(entity);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = repository.require(id);
        AssertionUtils.must(entity.canDelete(), "只有草稿可删除");
        repository.delete(entity);
    }

    private void validateForSubmit(PurchaseSampleApplication entity) {
        // 规则：提交前校验业务规则

        // 规则：提交时必须有样料明细
        AssertionUtils.must(CollUtil.isNotEmpty(entity.getDetails()), "提交时必须有样料明细记录");

        // 规则：客户指定=是时，提交时供应商必须填写
        if (Boolean.TRUE.equals(entity.getCustomerDesignated())) {
            AssertionUtils.must(entity.getSupplier() != null, "客户指定时，供应商必须填写");
        }

        // 规则：每个明细的样品费总计不能为0（否则无法申请调放样付款，但无费用明细不校验）
        if (CollUtil.isNotEmpty(entity.getDetails())) {
            for (int i = 0; i < entity.getDetails().size(); i++) {
                var detail = entity.getDetails().get(i);
                detail.calculate();
                // 规则：无费用的明细跳过样品费校验
                if (detail.getSettlementMethod() == SettlementMethod.NO_FEE) {
                    continue;
                }
                AssertionUtils.must(
                    detail.getSampleFeeTotal() != null && detail.getSampleFeeTotal().compareTo(BigDecimal.ZERO) > 0,
                    "第" + (i + 1) + "条明细的样品费总计为0，无法申请调放样付款"
                );
            }
        }

        // 重新计算申请单金额合计
        entity.recalculate();
    }

    private void copyDtoToEntity(PurchaseSampleApplicationDto dto, PurchaseSampleApplication entity) {
        entity.setSampleCategory(dto.getSampleCategory());
        entity.setApplicationCategory(dto.getApplicationCategory());
        entity.setPurchaseManagerId(dto.getPurchaseManagerId());
        entity.setPurchaseManager(dto.getPurchaseManager());
        entity.setDepartment(dto.getDepartment());
        entity.setBizRemark(dto.getBizRemark());
        entity.setPurchaseRemark(dto.getPurchaseRemark());
        entity.setCurrency(dto.getCurrency());
        entity.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        entity.setCustomerShortName(dto.getCustomerShortName());
        entity.setCustomerDesignated(dto.getCustomerDesignated());

        if (dto.getCustomerId() != null) {
            entity.setCustomer(customerRepository.require(dto.getCustomerId()));
        } else {
            entity.setCustomer(null);
        }

        if (dto.getSupplierId() != null) {
            entity.setSupplier(supplierRepository.require(dto.getSupplierId()));
        } else {
            entity.setSupplier(null);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public List<PurchaseSampleDetailDto> saveDetails(Long applicationId, List<PurchaseSampleDetailDto> detailDtos) {
        var entity = repository.findByIdWithDetails(applicationId).orElseThrow(() -> new RuntimeException("申请单不存在"));
        AssertionUtils.must(entity.canEdit(), "只有草稿可编辑明细");
        if (detailDtos == null) {
            detailDtos = new ArrayList<>();
        }
        var saved = new ArrayList<PurchaseSampleDetail>();
        for (int i = 0; i < detailDtos.size(); i++) {
            PurchaseSampleDetailDto dto = detailDtos.get(i);
            // 规则：必填字段校验
            AssertionUtils.must(StrUtil.isNotBlank(dto.getDevRequirement()), "第" + (i + 1) + "条明细的开发需求不能为空");
            AssertionUtils.must(dto.getSamplePieceCount() != null, "第" + (i + 1) + "条明细的样衣件数不能为空");
            AssertionUtils.must(dto.getSampleConsumption() != null, "第" + (i + 1) + "条明细的样品单耗不能为空");
            AssertionUtils.must(dto.getApplicationQuantity() != null, "第" + (i + 1) + "条明细的申请数量不能为空");
            var detail = Optional.ofNullable(dto.getId())
                .flatMap(entity::findDetail)
                .orElseGet(entity::createDetail);
            copyDetailDtoToEntity(dto, detail);
            detail.calculate();
            saved.add(detail);
        }
        entity.recalculate();
        repository.save(entity);
        return saved.stream().map(converter::toDetailDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteDetails(Long applicationId, List<Long> detailIds) {
        var entity = repository.require(applicationId);
        AssertionUtils.must(entity.canEdit(), "只有草稿可删除明细");
        entity.removeDetails(detailIds);
        entity.recalculate();
        repository.save(entity);
    }

    private void copyDetailDtoToEntity(PurchaseSampleDetailDto dto, PurchaseSampleDetail entity) {
        entity.setDevRequirement(dto.getDevRequirement());
        entity.setStyleNo(dto.getStyleNo());
        entity.setColor(dto.getColor());
        entity.setSamplePieceCount(dto.getSamplePieceCount());
        entity.setSampleConsumption(dto.getSampleConsumption());
        entity.setConsumptionUnit(dto.getConsumptionUnit());
        entity.setDemandQuantity(dto.getDemandQuantity());
        entity.setApplicationQuantity(dto.getApplicationQuantity());
        entity.setCategory(dto.getCategory());
        entity.setMaterialNo(dto.getMaterialNo());
        entity.setDeliveryDate(dto.getDeliveryDate());
        entity.setSettlementMethod(dto.getSettlementMethod());
        entity.setInvoiceType(dto.getInvoiceType());
        entity.setCurrency(dto.getCurrency());
        entity.setBulkUnitPrice(dto.getBulkUnitPrice());
        entity.setSampleUnitPrice(dto.getSampleUnitPrice());
        entity.setSampleFee(dto.getSampleFee());
        entity.setSmallBatchMachineFee(dto.getSmallBatchMachineFee());
        entity.setDyeingSmallVatFee(dto.getDyeingSmallVatFee());
        entity.setPatternFee(dto.getPatternFee());
        entity.setOtherFee(dto.getOtherFee());
        entity.setOtherFeeDescription(dto.getOtherFeeDescription());
        entity.setSavedAmount(dto.getSavedAmount());
        entity.setRemark(dto.getRemark());
    }
}
