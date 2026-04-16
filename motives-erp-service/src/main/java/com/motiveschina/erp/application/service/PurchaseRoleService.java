package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.PurchaseRoleConverter;
import com.motiveschina.erp.application.model.dto.PurchaseRoleDto;
import com.motiveschina.erp.application.model.query.PurchaseRoleQuery;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.user.DingUserPurchaseRoleRepository;
import com.motiveschina.erp.domain.sys.user.PurchaseRole;
import com.motiveschina.erp.domain.sys.user.PurchaseRoleRepository;
import com.motiveschina.erp.domain.sys.user.PurchaseRoleStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseRoleService {

    private final PurchaseRoleRepository purchaseRoleRepository;
    private final DingUserPurchaseRoleRepository dingUserPurchaseRoleRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final PurchaseRoleConverter purchaseRoleConverter;

    @Transactional(rollbackFor = Exception.class)
    public PurchaseRoleDto save(PurchaseRoleDto dto) {
        var entity = Optional.ofNullable(dto.getId())
            .map(purchaseRoleRepository::require)
            .orElseGet(PurchaseRole::new);
        AssertionUtils.must(purchaseRoleRepository.findByIdIsNotAndCode(dto.getId(), dto.getCode()).isEmpty(), "角色编码已存在");
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        if (entity.getStatus() == null) {
            entity.setStatus(PurchaseRoleStatus.DRAFT);
        }
        return purchaseRoleConverter.toDto(purchaseRoleRepository.save(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseRoleDto enable(Long id) {
        var entity = purchaseRoleRepository.require(id);
        entity.enable();
        purchaseRoleRepository.save(entity);
        return purchaseRoleConverter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseRoleDto disable(Long id) {
        var materialCount = bulkMaterialRepository.countByPurchaseRoleId(id);
        AssertionUtils.must(materialCount == 0, "该采购角色已分配给 " + materialCount + " 个物料，请先选择替代角色后再禁用");
        
        var entity = purchaseRoleRepository.require(id);
        entity.disable();
        purchaseRoleRepository.save(entity);
        return purchaseRoleConverter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseRoleDto disableWithReplacement(Long id, Long replacementRoleId) {
        var entity = purchaseRoleRepository.require(id);
        var replacementRole = purchaseRoleRepository.require(replacementRoleId);
        
        var materials = bulkMaterialRepository.findByPurchaseRoleId(id);
        for (BulkMaterial material : materials) {
            material.setPurchaseRole(replacementRole);
        }
        bulkMaterialRepository.saveAll(materials);
        
        var schedules = materialPurchaseScheduleRepository.findByBulkMaterial_IdIn(materials.stream().map(BulkMaterial::getId).toList());
        for (MaterialPurchaseSchedule schedule : schedules) {
            schedule.setPurchaseRole(replacementRole);
        }
        materialPurchaseScheduleRepository.saveAll(schedules);
        
        entity.disable();
        purchaseRoleRepository.save(entity);
        return purchaseRoleConverter.toDto(entity);
    }

    public long countMaterialsByPurchaseRoleId(Long purchaseRoleId) {
        return bulkMaterialRepository.countByPurchaseRoleId(purchaseRoleId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var userCount = dingUserPurchaseRoleRepository.findByPurchaseRoleId(id).size();
        AssertionUtils.must(userCount == 0, "该采购角色已分配给 " + userCount + " 个用户，请先取消分配后再删除");
        purchaseRoleRepository.delete(purchaseRoleRepository.require(id));
    }

    public Optional<PurchaseRoleDto> getById(Long id) {
        return purchaseRoleRepository.findById(id).map(purchaseRoleConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<PurchaseRoleDto> list() {
        return purchaseRoleRepository.findAll().stream()
            .filter(role -> role.getStatus() == PurchaseRoleStatus.ENABLED)
            .map(purchaseRoleConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<PurchaseRoleDto> query(PurchaseRoleQuery query, Pageable pageable) {
        var spec = Specifications.query(PurchaseRole.class)
            .and(StringUtils.isNotBlank(query.getCode()), (root, q, b) -> b.equal(root.get(PurchaseRole.Fields.code), query.getCode()))
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(PurchaseRole.Fields.name), "%" + query.getName() + "%"))
            .getSpec();
        return purchaseRoleRepository.findAll(spec, pageable).map(purchaseRoleConverter::toDto);
    }
}
