package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialDevOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevDetailDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.application.model.query.MaterialDevOrderQuery;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.develop.bom.SampleBomRepository;
import com.motiveschina.erp.domain.develop.order.SampleOrderRepository;
import com.motiveschina.erp.domain.material.develop.*;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.material.MaterialStatus;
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
    private final MaterialRepository materialRepository;
    private final MaterialDevOrderRepository materialDevOrderRepository;
    private final SampleBomRepository sampleBomRepository;
    private final SampleOrderRepository sampleOrderRepository;

    private final MaterialDevOrderConverter materialDevOrderConverter;

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrderDto save(MaterialDevOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(materialDevOrderRepository::require)
            .orElseGet(MaterialDevOrder::new);
        AssertionUtils.must(order.getStatus() == null || order.getStatus() == MaterialDevOrderStatus.DRAFT, "非草稿不可编辑");

        order.setCategory(dto.getCategory());
        order.setStyle(Optional.ofNullable(dto.getStyleId()).map(styleRepository::require).orElse(null));
        order.setSeason(dto.getSeason());
        order.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        order.setRemark(dto.getRemark());
        order.setSampleBomId(dto.getSampleBomId());
        order.setSampleOrderId(dto.getSampleOrderId());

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
    public MaterialDevOrderDto createFromBom(Long sampleOrderId, Long sampleBomId, MaterialDevOrderDto dto) {
        var sampleOrder = sampleOrderRepository.require(sampleOrderId);

        dto.setSampleOrderId(sampleOrderId);
        dto.setSampleBomId(sampleBomId);

        if (sampleOrder.getCustomer() != null) {
            dto.setCustomerId(sampleOrder.getCustomer().getId());
        }
        if (sampleOrder.getStyle() != null) {
            dto.setStyleId(sampleOrder.getStyle().getId());
            dto.setSeason(sampleOrder.getStyle().getStyleSeason());
        }

        return save(dto);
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
        return materialDevOrderRepository.findByIdWithDetails(id)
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
    public MaterialDevOrderDto withdraw(Long id) {
        var order = materialDevOrderRepository.require(id);
        // 规则：根据当前状态执行对应撤回
        if (order.getStatus() == MaterialDevOrderStatus.PENDING) {
            order.withdrawToDraft();
        } else if (order.getStatus() == MaterialDevOrderStatus.COMPLETED) {
            order.withdrawToOngoing();
        } else {
            throw BusinessException.of("当前状态不可撤回");
        }
        materialDevOrderRepository.save(order);
        return materialDevOrderRepository.findByIdWithRequirements(id)
            .map(materialDevOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialDevRequirementDto> saveRequirements(Long orderId, List<MaterialDevRequirementDto> requirementDtos) {
        var order = materialDevOrderRepository.findByIdWithRequirements(orderId).orElseThrow(() -> BusinessException.of("开发单不存在"));
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DRAFT, "仅草稿可保存开发需求");
        if (requirementDtos == null) {
            requirementDtos = new ArrayList<>();
        }
        var saved = new ArrayList<MaterialDevRequirement>();
        for (MaterialDevRequirementDto dto : requirementDtos) {
            var req = Optional.ofNullable(dto.getId())
                .flatMap(order::findRequirement)
                .orElseGet(order::createRequirement);
            // 规则：物料名称必填
            AssertionUtils.must(StringUtils.isNotBlank(dto.getMaterialName()), "物料名称不能为空");
            req.setMaterialName(dto.getMaterialName());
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
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DRAFT, "仅草稿可删除开发需求");
        order.removeRequirements(requirementIds);
        materialDevOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialDevDetailDto> saveDetails(Long orderId, List<MaterialDevDetailDto> detailDtos) {
        var order = materialDevOrderRepository.findByIdWithDetails(orderId).orElseThrow(() -> BusinessException.of("开发单不存在"));
        // 规则：仅待办或开发中可保存采购明细
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.PENDING || order.getStatus() == MaterialDevOrderStatus.ONGOING, "仅待办或开发中可保存采购明细");
        if (detailDtos == null) {
            detailDtos = new ArrayList<>();
        }
        var saved = new ArrayList<MaterialDevDetail>();
        for (MaterialDevDetailDto dto : detailDtos) {
            var detail = Optional.ofNullable(dto.getId())
                .flatMap(order::findDetail)
                .orElseGet(order::createDetail);

            // 绑定物料逻辑
            if (dto.getMaterialId() != null) {
                var material = materialRepository.require(dto.getMaterialId());
                
                // 规则：只能选择草稿状态的物料
                AssertionUtils.must(material.getStatus() == MaterialStatus.DRAFT, "只能选择草稿状态的物料");
                
                // 规则：物料必须未绑定，或已绑定到当前开发单（允许修改现有明细）
                AssertionUtils.must(
                    material.getMaterialDevOrder() == null || Objects.equals(material.getMaterialDevOrder().getId(), orderId), 
                    "物料已被其他开发单绑定，不能重复使用"
                );
                
                // 绑定物料到当前开发单
                material.bindToDevOrder(order);
                materialRepository.save(material);
                
                detail.setMaterial(material);
            } else {
                // 解绑物料（如果明细清空了物料）
                if (detail.getMaterial() != null) {
                    var oldMaterial = detail.getMaterial();
                    oldMaterial.unbindFromDevOrder();
                    materialRepository.save(oldMaterial);
                    detail.setMaterial(null);
                }
            }

            detail.setSupplier(dto.getSupplierId() != null ? supplierRepository.require(dto.getSupplierId()) : null);
            detail.setDevCategory(dto.getDevCategory());
            detail.setSituationDescription(dto.getSituationDescription());
            saved.add(detail);
        }
        materialDevOrderRepository.save(order);
        return saved.stream().map(materialDevOrderConverter::toDetailDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteDetails(Long orderId, List<Long> detailIds) {
        var order = materialDevOrderRepository.require(orderId);
        // 规则：仅待办或开发中可删除采购明细
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.PENDING || order.getStatus() == MaterialDevOrderStatus.ONGOING, "仅待办或开发中可删除采购明细");
        
        // 解绑物料
        var removedDetails = order.removeDetails(detailIds);
        for (MaterialDevDetail detail : removedDetails) {
            if (detail.getMaterial() != null) {
                var material = detail.getMaterial();
                material.unbindFromDevOrder();
                materialRepository.save(material);
            }
        }
        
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
