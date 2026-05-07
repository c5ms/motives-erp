package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleMaterialRequestConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.SampleMaterialRequestDto;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.develop.bom.SampleBom;
import com.motiveschina.erp.domain.develop.bom.SampleBomRepository;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequest;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestRepository;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestStatus;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestType;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 样料申请单服务
 */
@Service
@RequiredArgsConstructor
public class SampleMaterialRequestService {

    private final SampleMaterialRequestRepository sampleMaterialRequestRepository;
    private final SampleBomRepository sampleBomRepository;
    private final SupplierRepository supplierRepository;
    private final SampleMaterialRequestConverter sampleMaterialRequestConverter;

    @Transactional(rollbackFor = Exception.class)
    public SampleMaterialRequestDto create(Long sampleOrderId, Long sampleBomId, SampleMaterialRequestType requestType) {
        var bom = sampleBomRepository.require(sampleBomId);
        AssertionUtils.must(bom.canCreateSampleMaterialRequest(), "无需求量，无法创建样料采购单");

        var request = new SampleMaterialRequest();
        request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_SAMPLE_ORDER));
        request.setSampleOrderId(sampleOrderId);
        request.setSampleBomId(sampleBomId);
        request.setRequestType(requestType);
        request.setStatus(SampleMaterialRequestStatus.PENDING);

        request.setMaterial(bom.getMaterial());
        request.setMaterialName(bom.getMaterial().getInvoiceName());
        request.setMaterialCode(bom.getMaterial().getCode());
        request.setCategory(bom.getMaterial().getCategory());
        request.setUnit(bom.getMaterial().getBaseUnit());

        request.setDemandQty(bom.getTotalDemandQty());
        request.setPurchaseQty(bom.getTotalDemandQty());

        sampleMaterialRequestRepository.save(request);

        return sampleMaterialRequestConverter.toDto(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleMaterialRequestDto save(SampleMaterialRequestDto dto) {
        var request = Optional.ofNullable(dto.getId())
            .map(sampleMaterialRequestRepository::require)
            .orElseThrow();

        AssertionUtils.must(request.getStatus() == SampleMaterialRequestStatus.PENDING,
            "只有未完成状态可编辑");

        if (dto.getSupplierId() != null) {
            var supplier = supplierRepository.require(dto.getSupplierId());
            request.setSupplier(supplier);
        }
        request.setUnitPrice(dto.getUnitPrice());
        request.setCurrency(dto.getCurrency());
        request.setExpectedDate(dto.getExpectedDate());
        request.setDemandQty(dto.getDemandQty());
        request.setRemark(dto.getRemark());

        sampleMaterialRequestRepository.save(request);
        return sampleMaterialRequestConverter.toDto(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleMaterialRequestDto updatePurchaseQty(Long id, BigDecimal purchaseQty) {
        var request = sampleMaterialRequestRepository.require(id);
        AssertionUtils.must(request.getStatus() == SampleMaterialRequestStatus.PENDING,
            "只有未完成状态可修改采购数量");

        request.setPurchaseQty(purchaseQty);
        sampleMaterialRequestRepository.save(request);
        return sampleMaterialRequestConverter.toDto(request);
    }

    /**
     * 标记完成
     * 规则：只有未完成状态可标记完成
     * 联动：重新计算BOM齐备状态
     */
    @Transactional(rollbackFor = Exception.class)
    public SampleMaterialRequestDto confirmCompleted(Long id) {
        var request = sampleMaterialRequestRepository.require(id);
        AssertionUtils.must(request.getStatus() == SampleMaterialRequestStatus.PENDING,
            "只有未完成状态可标记完成");

        request.setStatus(SampleMaterialRequestStatus.COMPLETED);
        sampleMaterialRequestRepository.save(request);

        var bom = sampleBomRepository.require(request.getSampleBomId());
        List<SampleMaterialRequest> requests = sampleMaterialRequestRepository.findBySampleBomId(request.getSampleBomId());
        boolean isReady = bom.calculateIsReady(requests);
        bom.setIsReady(isReady);
        sampleBomRepository.save(bom);

        return sampleMaterialRequestConverter.toDto(request);
    }

    /**
     * 取消完成标记
     * 规则：只有已完成状态可取消完成
     * 联动：重新计算BOM齐备状态
     */
    @Transactional(rollbackFor = Exception.class)
    public SampleMaterialRequestDto cancelCompleted(Long id) {
        var request = sampleMaterialRequestRepository.require(id);
        AssertionUtils.must(request.getStatus() == SampleMaterialRequestStatus.COMPLETED,
            "只有已完成状态可取消完成");

        request.setStatus(SampleMaterialRequestStatus.PENDING);
        sampleMaterialRequestRepository.save(request);

        var bom = sampleBomRepository.require(request.getSampleBomId());
        List<SampleMaterialRequest> requests = sampleMaterialRequestRepository.findBySampleBomId(request.getSampleBomId());
        boolean isReady = bom.calculateIsReady(requests);
        bom.setIsReady(isReady);
        sampleBomRepository.save(bom);

        return sampleMaterialRequestConverter.toDto(request);
    }

    @Transactional(readOnly = true)
    public Optional<SampleMaterialRequestDto> getById(Long id) {
        return sampleMaterialRequestRepository.findById(id)
            .map(sampleMaterialRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<SampleMaterialRequestDto> getBySampleOrderId(Long sampleOrderId) {
        return sampleMaterialRequestRepository.findBySampleOrderId(sampleOrderId)
            .stream()
            .map(sampleMaterialRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<SampleMaterialRequestDto> query(String keyword, MaterialCategory category, SampleMaterialRequestStatus status, Pageable pageable) {
        var spec = Specifications.query(SampleMaterialRequest.class)
            .and(StringUtils.isNotBlank(keyword), (r, q, b) ->
                b.or(
                    b.like(r.get(SampleMaterialRequest.Fields.no).as(String.class), "%" + keyword + "%"),
                    b.like(r.get(SampleMaterialRequest.Fields.materialName), "%" + keyword + "%")))
            .and(category != null, (r, q, b) -> b.equal(r.get(SampleMaterialRequest.Fields.category), category))
            .and(status != null, (r, q, b) -> b.equal(r.get(SampleMaterialRequest.Fields.status), status))
            .getSpec();
        return sampleMaterialRequestRepository.findAll(spec, pageable)
            .map(sampleMaterialRequestConverter::toDto);
    }
}
