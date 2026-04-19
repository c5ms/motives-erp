package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchasePositionDto;
import com.motiveschina.erp.application.model.query.PurchasePositionQuery;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibilityRepository;
import com.motiveschina.erp.domain.sys.user.position.PurchasePosition;
import com.motiveschina.erp.domain.sys.user.position.PurchasePositionRepository;
import com.motiveschina.erp.domain.sys.user.position.PurchasePositionStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 采购岗位服务。
 * 提供采购岗位的 CRUD 操作，包括创建、查询、启用、禁用、删除。
 */
@Service
@RequiredArgsConstructor
public class PurchasePositionService {

    private final PurchasePositionRepository purchasePositionRepository;
    private final UserPurchaseResponsibilityRepository userPurchaseResponsibilityRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final ModelMapper modelMapper;

    @Transactional(rollbackFor = Exception.class)
    public PurchasePositionDto save(PurchasePositionDto dto) {
        var entity = Optional.ofNullable(dto.getId())
            .map(purchasePositionRepository::require)
            .orElseGet(PurchasePosition::new);
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        if (entity.getStatus() == null) {
            entity.setStatus(PurchasePositionStatus.DRAFT);
        }
        return modelMapper.map(purchasePositionRepository.save(entity), PurchasePositionDto.class);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchasePositionDto enable(Long id) {
        var entity = purchasePositionRepository.require(id);
        entity.enable();
        purchasePositionRepository.save(entity);
        return modelMapper.map(entity, PurchasePositionDto.class);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchasePositionDto disable(Long id) {
        var materialCount = bulkMaterialRepository.countByPurchasePositionId(id);
        AssertionUtils.must(materialCount == 0, "该采购岗位已分配给 " + materialCount + " 个物料，请先选择替代岗位后再禁用");
        
        var entity = purchasePositionRepository.require(id);
        entity.disable();
        purchasePositionRepository.save(entity);
        return modelMapper.map(entity, PurchasePositionDto.class);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchasePositionDto disableWithReplacement(Long id, Long replacementPositionId) {
        var entity = purchasePositionRepository.require(id);
        var replacementPosition = purchasePositionRepository.require(replacementPositionId);
        
        validatePositionEnabled(replacementPosition);
        
        var materials = bulkMaterialRepository.findByPurchasePositionId(id);
        for (BulkMaterial material : materials) {
            material.setPurchasePosition(replacementPosition);
        }
        bulkMaterialRepository.saveAll(materials);
        
        var schedules = materialPurchaseScheduleRepository.findByBulkMaterial_IdIn(materials.stream().map(BulkMaterial::getId).toList());
        for (MaterialPurchaseSchedule schedule : schedules) {
            schedule.setPurchasePosition(replacementPosition);
        }
        materialPurchaseScheduleRepository.saveAll(schedules);
        
        entity.disable();
        purchasePositionRepository.save(entity);
        return modelMapper.map(entity, PurchasePositionDto.class);
    }

    /**
     * 校验岗位必须为启用状态
     */
    private void validatePositionEnabled(PurchasePosition position) {
        AssertionUtils.must(position.getStatus() == PurchasePositionStatus.ENABLED,
            "采购岗位 [" + position.getName() + "] 未启用，无法使用");
    }

    public long countMaterialsByPurchasePositionId(Long purchasePositionId) {
        return bulkMaterialRepository.countByPurchasePositionId(purchasePositionId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var userCount = userPurchaseResponsibilityRepository.findByPositionId(id).size();
        AssertionUtils.must(userCount == 0, "该采购岗位已分配给 " + userCount + " 个用户，请先取消分配后再删除");
        purchasePositionRepository.delete(purchasePositionRepository.require(id));
    }

    public Optional<PurchasePositionDto> getById(Long id) {
        return purchasePositionRepository.findById(id).map(e -> modelMapper.map(e, PurchasePositionDto.class));
    }

    @Transactional(readOnly = true)
    public List<PurchasePositionDto> list() {
        return purchasePositionRepository.findAll().stream()
            .filter(position -> position.getStatus() == PurchasePositionStatus.ENABLED)
            .map(e -> modelMapper.map(e, PurchasePositionDto.class))
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<PurchasePositionDto> query(PurchasePositionQuery query, Pageable pageable) {
        var spec = Specifications.query(PurchasePosition.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(PurchasePosition.Fields.name), "%" + query.getName() + "%"))
            .getSpec();
        return purchasePositionRepository.findAll(spec, pageable).map(e -> modelMapper.map(e, PurchasePositionDto.class));
    }
}