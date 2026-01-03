package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.order.*;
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

    /**
     * 保存物料列表
     * <p>
     * 注意：只有 DRAFT 或 CANCELED 状态的物料才能修改，CONFIRMED 状态的物料不允许修改。
     * 因此修改物料不会影响已生成的物料计划，物料计划只在物料确认（confirmMaterial）时生成。
     *
     * @param planId       执行计划ID
     * @param materialDtos 物料DTO列表
     * @return 保存后的物料列表
     */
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

                var material = materialRepository.require(dto.getMaterialId());
                bulkMaterial.setMaterial(material);
                bulkMaterial.setCategory(material.getCategory());
                bulkMaterial.setType(material.getType());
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
            AssertionUtils.mustNot(hasAnyMaterialSchedule, "该物料下有未完成物料采购计划，请取消这些计划后再删除物料！");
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
        var material = bulkMaterialRepository.require(materialId);

        material.revoke();
        bulkMaterialRepository.save(material);

        materialPlanManager.removeFor(material);
        return material;
    }

}
