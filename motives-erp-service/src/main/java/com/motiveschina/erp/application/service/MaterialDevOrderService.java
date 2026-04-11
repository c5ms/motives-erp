package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialDevOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRecordDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.application.model.query.MaterialDevOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.develop.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialDevOrderService {

    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final StyleRepository styleRepository;
    private final MaterialDevOrderRepository materialDevOrderRepository;

    private final MaterialDevOrderConverter materialDevOrderConverter;

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrderDto save(MaterialDevOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(materialDevOrderRepository::require)
            .orElseGet(MaterialDevOrder::new);
        AssertionUtils.must(order.getStatus() == null || order.getStatus() == MaterialDevOrderStatus.DRAFT, "非草稿不可编辑");

        order.setCategory(dto.getCategory());
        order.setStyle(Optional.ofNullable(dto.getStyleId()).map(styleRepository::require).orElse(null));
        if (order.getStyle() != null) {
        }
        order.setSeason(dto.getSeason());
        order.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        order.setRemark(dto.getRemark());

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_DEV_ORDER));
            order.setStatus(MaterialDevOrderStatus.DRAFT);
        }

        materialDevOrderRepository.save(order);
        return materialDevOrderRepository.findByIdWithRequirements(order.getId())
            .map(materialDevOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = materialDevOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "非草稿不可删除");
        materialDevOrderRepository.delete(order);
    }

    @Transactional(readOnly = true)
    public Page<MaterialDevOrderDto> query(MaterialDevOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialDevOrder.class)
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialDevOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getCategory()), (root, q, b) -> b.equal(root.get(MaterialDevOrder.Fields.category), query.getCategory()))
            .and(CollectionUtils.isNotEmpty(query.getStatusIn()), (root, q, b) -> root.get(MaterialDevOrder.Fields.status).in(query.getStatusIn()))
            .and(CollectionUtils.isEmpty(query.getStatusIn()) && Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialDevOrder.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(StringUtils.isNotBlank(query.getSeason()), (root, q, b) -> b.like(root.get("season"), "%" + query.getSeason().trim() + "%"))
            .getSpec();
        return materialDevOrderRepository.findAll(spec, pageable).map(materialDevOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrderDto submit(Long id) {
        var order = materialDevOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DRAFT, "非草稿不可提交");
        order.submit();
        materialDevOrderRepository.save(order);
        return materialDevOrderRepository.findByIdWithRequirements(id)
            .map(materialDevOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrderDto start(Long id) {
        var order = materialDevOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.PENDING, "仅待办可开始办理");
        order.startProcess(LocalDateTime.now());
        materialDevOrderRepository.save(order);
        return materialDevOrderRepository.findByIdWithRequirements(id)
            .map(materialDevOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrderDto complete(Long id) {
        var order = materialDevOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.ONGOING, "仅开发中可完成办理");
        order.completeProcess(LocalDateTime.now());
        materialDevOrderRepository.save(order);
        return materialDevOrderRepository.findByIdWithRequirements(id)
            .map(materialDevOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialDevRequirementDto> saveRequirements(Long orderId, List<MaterialDevRequirementDto> requirementDtos) {
        var order = materialDevOrderRepository.findByIdWithRequirements(orderId).orElseThrow(() -> BusinessException.of("开发单不存在"));
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DRAFT || order.getStatus() == MaterialDevOrderStatus.ONGOING, "仅草稿或开发中可保存开发需求");
        if (requirementDtos == null) {
            requirementDtos = new ArrayList<>();
        }
        var saved = new ArrayList<MaterialDevRequirement>();
        for (MaterialDevRequirementDto dto : requirementDtos) {
            var req = Optional.ofNullable(dto.getId())
                .flatMap(order::findRequirement)
                .orElseGet(order::createRequirement);
            req.setGarmentStyle(dto.getGarmentStyle());
            req.setUsePart(dto.getUsePart());
            req.setFactoryCountryRegion(dto.getFactoryCountryRegion());
            req.setQualityRequirement(dto.getQualityRequirement());
            req.setPriceRequirement(dto.getPriceRequirement());
            req.setColorRequirement(dto.getColorRequirement());
            req.setQuantityRequirement(dto.getQuantityRequirement());
            req.setUnit(dto.getUnit());
            req.setDeliveryRequirement(dto.getDeliveryRequirement());
            req.setInspectionRequirement(dto.getInspectionRequirement());
            req.setGarmentPostProcess(dto.getGarmentPostProcess());
            req.setOtherRequirement(dto.getOtherRequirement());
            saved.add(req);
        }
        materialDevOrderRepository.save(order);
        return saved.stream().map(materialDevOrderConverter::toRequirementDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteRequirements(Long orderId, List<Long> requirementIds) {
        var order = materialDevOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DRAFT || order.getStatus() == MaterialDevOrderStatus.ONGOING, "仅草稿或开发中可删除开发需求");
        order.removeRequirements(requirementIds);
        materialDevOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialDevRecordDto> saveRecords(Long orderId, List<MaterialDevRecordDto> recordDtos) {
        var order = materialDevOrderRepository.findByIdWithRecords(orderId).orElseThrow(() -> BusinessException.of("开发单不存在"));
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.ONGOING, "仅开发中可保存采购记录");
        if (recordDtos == null) {
            recordDtos = new ArrayList<>();
        }
        var saved = new ArrayList<MaterialDevRecord>();
        for (MaterialDevRecordDto dto : recordDtos) {
            var record = Optional.ofNullable(dto.getId())
                .flatMap(order::findRecord)
                .orElseGet(order::createRecord);
            record.setSupplier(dto.getSupplierId() != null ? supplierRepository.require(dto.getSupplierId()) : null);
            record.setDevCategory(dto.getDevCategory());
            record.setSituationRemark(dto.getSituationRemark());
            saved.add(record);
        }
        materialDevOrderRepository.save(order);
        return saved.stream().map(materialDevOrderConverter::toRecordDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteRecords(Long orderId, List<Long> recordIds) {
        var order = materialDevOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.ONGOING, "仅开发中可删除采购记录");
        order.removeRecords(recordIds);
        materialDevOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialDevOrderDto> getById(Long id) {
        return materialDevOrderRepository.findByIdWithRequirements(id).map(materialDevOrderConverter::toDto);
    }

    public Optional<MaterialDevOrderDto> getByNo(OrderNo no) {
        return materialDevOrderRepository.findByNo(no)
            .flatMap(o -> materialDevOrderRepository.findByIdWithRequirements(o.getId()))
            .map(materialDevOrderConverter::toDto);
    }
}
