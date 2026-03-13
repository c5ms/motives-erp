package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkMaterialConverter;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.bulk.bom.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkMaterialService {

    private final BulkBomGroupRepository bulkBomGroupRepository;
    private final BulkBomRepository bulkBomRepository;
    private final MaterialRepository materialRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;

    private final MaterialManager materialManager;
    private final BulkMaterialConverter bulkMaterialConverter;

    @Transactional(rollbackFor = Exception.class)
    public List<BulkMaterialDto> saveMaterials(Long groupId, List<BulkMaterialDto> materialDtos) {
        var group = bulkBomGroupRepository.require(groupId);
        var bom = group.getBom();
        var sortNum = new LongAdder();

        var materials = materialDtos.stream().map(dto -> {
                sortNum.increment();

                BulkMaterial bulkMaterial;

                if (dto.getId() != null) {
                    bulkMaterial = bulkMaterialRepository.require(dto.getId());
                    AssertionUtils.must(bulkMaterial.getGroup().hasTheSameId(groupId), "物料不属于该分组");
                } else {
                    bulkMaterial = group.createNewMaterial();
                }

                AssertionUtils.mustNot(bulkMaterial.isConformed(), "id=" + bulkMaterial.getId() + "的该物料已确认，不允许修改！");

                bulkMaterial.setName(dto.getName());
                bulkMaterial.setPart(dto.getPart());
                bulkMaterial.setSortNum(sortNum.intValue());
                bulkMaterial.setAcquireType(dto.getAcquireType());
                bulkMaterial.setRemark(dto.getRemark());
                bulkMaterial.setCustomerMaterialCode(dto.getCustomerMaterialCode());
                bulkMaterial.setCustomerSpecified(BooleanUtils.isTrue(dto.getIsCustomerSpecified()));
                bulkMaterial.setProgress(dto.getProgress());
                bulkMaterial.setQuotationConsumption(dto.getQuotationConsumption());
                bulkMaterial.setOrderConsumption(dto.getOrderConsumption());
                bulkMaterial.setConsumptionSeparated(BooleanUtils.isTrue(dto.getIsConsumptionSeparated()));
                bulkMaterial.setSkuBased(BooleanUtils.isTrue(dto.getIsSkuBased()));
                bulkMaterial.setBom(bom);

                if (bulkMaterial.isNew()) {
                    bulkMaterial.setCategory(dto.getCategory());
                }
                if (!group.isConsumptionSeparated()) {
                    bulkMaterial.setConsumptionSeparated(false);
                }
                if (CollectionUtils.isEmpty(group.getSkus())) {
                    bulkMaterial.setSkuBased(false);
                }
                if (null != dto.getMaterialId()) {
                    var material = materialRepository.require(dto.getMaterialId());
                    bulkMaterial.setMaterial(material);
                } else {
                    bulkMaterial.setMaterial(null);
                    bulkMaterial.setType(null);
                }

                if (!bulkMaterial.isSkuBased()) {
                    bulkMaterial.getSkuConfigs().clear();
                } else {
                    var skus = group.getSkus().stream().map(BulkBomSku::getCode).collect(Collectors.toSet());
                    bulkMaterial.setSkuConfigs(
                        CollectionUtils.emptyIfNull(dto.getSkuConfigs())
                            .stream()
                            .filter(configDto -> skus.contains(configDto.getSkuCode()))
                            .map(configDto -> {
                                var config = new BulkMaterialSkuConfig();
                                config.setSkuCode(configDto.getSkuCode());
                                config.setMaterialId(configDto.getMaterialId());
                                return config;
                            })
                            .toList()
                    );
                }

                if (!bulkMaterial.isConsumptionSeparated()) {
                    bulkMaterial.getConsumptions().clear();
                } else {
                    var sizes = bom.getSizes().stream().map(BulkBomSize::getSize).collect(Collectors.toSet());
                    bulkMaterial.setConsumptions(
                        CollectionUtils.emptyIfNull(dto.getConsumptions())
                            .stream()
                            .filter(consumptionDto -> sizes.contains(consumptionDto.getGarmentSize()))
                            .map(consumptionDto -> {
                                var consumption = new BulkMaterialConsumption();
                                consumption.setGarmentSize(consumptionDto.getGarmentSize());
                                consumption.setOrderConsumption(consumptionDto.getOrderConsumption());
                                return consumption;
                            })
                            .toList()
                    );

                }

                return bulkMaterial;
            })
            .toList();

        bulkMaterialRepository.saveAll(materials);
        bulkBomGroupRepository.save(group);
        if (bom != null) {
            bom.markMrpDirty();
            bulkBomRepository.save(bom);
        }
        return materials.stream().map(bulkMaterialConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(List<Long> materialIds) {
        var materials = bulkMaterialRepository.findAllById(materialIds);

        for (BulkMaterial material : materials) {
            var bom = material.getBom();
            var hasAnyMaterialSchedule = materialPurchaseScheduleRepository.existsByBulkMaterialId(material.getId());
            AssertionUtils.mustNot(hasAnyMaterialSchedule, "该物料下有物料采购计划，请取消这些计划后再删除物料！");
            bulkMaterialRepository.delete(material);
            materialManager.removeFor(material);
            if (bom != null) {
                bom.markMrpDirty();
                bulkBomRepository.save(bom);
            }
        }

    }

    @Transactional(rollbackFor = Exception.class)
    public BulkMaterialDto confirmMaterial(Long materialId) {
        var material = bulkMaterialRepository.require(materialId);
        material.confirm();
        bulkMaterialRepository.save(material);
        if (material.getBom() != null) {
            material.getBom().markMrpDirty();
            bulkBomRepository.save(material.getBom());
        }
        return bulkMaterialConverter.toDto(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkMaterialDto revokeMaterial(Long materialId) {
        var hasAnyMaterialSchedule = materialPurchaseScheduleRepository.existsByBulkMaterialId(materialId);
        AssertionUtils.mustNot(hasAnyMaterialSchedule, "该物料下有物料采购计划，请取消这些计划后再取消物料！");

        var material = bulkMaterialRepository.require(materialId);
        material.revoke();
        bulkMaterialRepository.save(material);

        materialManager.removeFor(material);
        if (material.getBom() != null) {
            material.getBom().markMrpDirty();
            bulkBomRepository.save(material.getBom());
        }
        return bulkMaterialConverter.toDto(material);
    }

}
