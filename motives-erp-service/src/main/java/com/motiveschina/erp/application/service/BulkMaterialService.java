package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.order.BulkOrder;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.LongAdder;

@Service
@RequiredArgsConstructor
public class BulkMaterialService {

    private final BulkPlanRepository bulkPlanRepository;
    private final MaterialRepository materialRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialScheduleRepository materialScheduleRepository;

    private final MaterialPlanManager materialPlanManager;

    @Transactional(rollbackFor = Exception.class)
    public List<BulkMaterial> saveMaterials(Long planId, List<BulkMaterialDto> materialDtos) {
        var plan = bulkPlanRepository.require(planId);
        var sortNum = new LongAdder();

        var materials = materialDtos.stream().map(dto -> {
                sortNum.increment();

                var bulkMaterial = Optional.ofNullable(dto.getId())
                    .flatMap(plan::findMaterial)
                    .orElseGet(plan::createNewMaterial);

                AssertionUtils.mustNot(bulkMaterial.isConformed(), "id=" + bulkMaterial.getId() + "的该物料已确认，不允许修改！");

                if(bulkMaterial.isNew()){
                    bulkMaterial.setCategory(dto.getCategory());
                }

                if(null!=dto.getMaterialId()){
                    var material = materialRepository.require(dto.getMaterialId());
                    bulkMaterial.setMaterial(material);
                    bulkMaterial.setType(material.getType());
                }else{
                    bulkMaterial.setMaterial(null);
                    bulkMaterial.setType(null);
                }

                bulkMaterial.setName(dto.getName());
                bulkMaterial.setPart(dto.getPart());
                bulkMaterial.setStyleNo(plan.getStyleNo());
                bulkMaterial.setSortNum(sortNum.intValue());
                bulkMaterial.setAcquireType(dto.getAcquireType());
                bulkMaterial.setRemark(dto.getRemark());
                bulkMaterial.setProgress(dto.getProgress());
                bulkMaterial.setConsumption(dto.getConsumption());
                bulkMaterial.setColorSeparated(BooleanUtils.isTrue(dto.getIsColorSeparated()));
                bulkMaterial.setSizeSeparated(BooleanUtils.isTrue(dto.getIsSizeSeparated()));
                bulkMaterial.setConsumptionSeparated(BooleanUtils.isTrue(dto.getIsConsumptionSeparated()));
                bulkMaterial.setLossRate(dto.getLossRate());
                bulkMaterial.setColor(DomainUtils.normalizeColor(dto.getColor()));
                bulkMaterial.setSize(DomainUtils.normalizeSize(dto.getSize()));
                bulkMaterial.setColors(
                    CollectionUtils.emptyIfNull(dto.getColors())
                        .stream()
                        .map(colorDto -> {
                            var color = new BulkMaterialColor();
                            color.setGarmentColor(colorDto.getGarmentColor());
                            color.setMaterialColor(colorDto.getMaterialColor());
                            return color;
                        })
                        .toList()
                );
                bulkMaterial.setSizes(
                    CollectionUtils.emptyIfNull(dto.getSizes())
                        .stream()
                        .map(sizeDto -> {
                            var size = new BulkMaterialSize();
                            size.setGarmentSize(sizeDto.getGarmentSize());
                            size.setMaterialSize(sizeDto.getMaterialSize());
                            return size;
                        })
                        .toList()
                );
                bulkMaterial.setConsumptions(
                    CollectionUtils.emptyIfNull(dto.getConsumptions())
                        .stream()
                        .map(consumptionDto -> {
                            var consumption = new BulkMaterialConsumption();
                            consumption.setGarmentSize(consumptionDto.getGarmentSize());
                            consumption.setMaterialConsumption(consumptionDto.getMaterialConsumption());
                            return consumption;
                        })
                        .toList()
                );

                return bulkMaterial;
            })
            .toList();

        bulkMaterialRepository.saveAll(materials);
        bulkPlanRepository.save(plan);
        return materials;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterials(List<Long> materialIds) {
        var materials = bulkMaterialRepository.findAllById(materialIds);

        for (BulkMaterial material : materials) {
            var hasAnyMaterialSchedule = materialScheduleRepository.existsByBulkMaterialId(material.getId());
            AssertionUtils.mustNot(hasAnyMaterialSchedule, "该物料下有物料采购计划，请取消这些计划后再删除物料！");
            bulkMaterialRepository.delete(material);
            materialPlanManager.removeFor(material);
        }

    }

    @Transactional(rollbackFor = Exception.class)
    public BulkMaterial confirmMaterial(Long materialId) {
        var material = bulkMaterialRepository.require(materialId);
        material.confirm();
        bulkMaterialRepository.save(material);

        // generate requirement for the material if the plan is effective
        for (BulkOrder order : material.getPlan().getOrders()) {
            if (order.isEffective()) {
                materialPlanManager.createFor(material, order);
            }
        }

        return material;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkMaterial revokeMaterial(Long materialId) {
        var hasAnyMaterialSchedule = materialScheduleRepository.existsByBulkMaterialId(materialId);
        AssertionUtils.mustNot(hasAnyMaterialSchedule, "该物料下有物料采购计划，请取消这些计划后再取消物料！");

        var material = bulkMaterialRepository.require(materialId);
        material.revoke();
        bulkMaterialRepository.save(material);

        materialPlanManager.removeFor(material);
        return material;
    }

}
