package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.application.model.dto.SalesOrderMaterialColorDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialSizeDto;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.order.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class SalesOrderTemplate {

    private final MaterialRepository materialRepository;

    public void merge(SalesOrderMaterial soMat, SalesOrderMaterialDto dto){
        var material = materialRepository.require(dto.getMaterialId());

        soMat.setCategory(dto.getCategory());
        soMat.setPart(dto.getPart());
        soMat.setMaterialId(dto.getMaterialId());
        soMat.setSubcategory(material.getSubcategory());
        soMat.setSpecification(dto.getSpecification());
        soMat.setComposition(dto.getComposition());
        soMat.setWidth(dto.getWidth());
        soMat.setGramWeight(dto.getGramWeight());
        soMat.setUnit(dto.getUnit());
        soMat.setAcquireType(dto.getAcquireType());
        soMat.setOrderId(dto.getOrderId());
        soMat.setBudgetPrice(dto.getBudgetPrice());
        soMat.setIsOverBudget(dto.getIsOverBudget());
        soMat.setRemark(dto.getRemark());
        soMat.setProgress(dto.getProgress());
        soMat.setConsumption(dto.getConsumption());
        soMat.setColorSeparated(Boolean.TRUE.equals(dto.getIsColorSeparated()));
        soMat.setSizeSeparated(Boolean.TRUE.equals(dto.getIsSizeSeparated()));
        soMat.setConsumptionSeparated(Boolean.TRUE.equals(dto.getIsConsumptionSeparated()));
        soMat.setLossRate(dto.getLossRate());
        soMat.setDemandQty(dto.getDemandQty());
        soMat.setSortNum(dto.getSortNum());
        soMat.setColor(dto.getColor());
        soMat.setSize(dto.getSize());
        soMat.setColors(toColors(dto.getColors()));
        soMat.setSizes(toSizes(dto.getSizes()));
        soMat.setConsumptions(toConsumptions(dto.getConsumptions()));
    }

    private List<SalesOrderMaterialColor> toColors(List<SalesOrderMaterialColorDto> colorDtos) {
        if (colorDtos == null) {
            return null;
        }
        return colorDtos.stream()
            .map(dto -> {
                var color = new SalesOrderMaterialColor();
                color.setGarmentColor(dto.getGarmentColor());
                color.setMaterialColor(dto.getMaterialColor());
                return color;
            })
            .collect(Collectors.toList());
    }

    private List<SalesOrderMaterialSize> toSizes(List<SalesOrderMaterialSizeDto> sizeDtos) {
        if (sizeDtos == null) {
            return null;
        }
        return sizeDtos.stream()
            .map(dto -> {
                var size = new SalesOrderMaterialSize();
                size.setGarmentSize(dto.getGarmentSize());
                size.setMaterialSize(dto.getMaterialSize());
                return size;
            })
            .collect(Collectors.toList());
    }

    private List<SalesOrderMaterialConsumption> toConsumptions(List<SalesOrderMaterialConsumptionDto> consumptionDtos) {
        if (consumptionDtos == null) {
            return null;
        }
        return consumptionDtos.stream()
            .map(dto -> {
                var consumption = new SalesOrderMaterialConsumption();
                consumption.setGarmentSize(dto.getGarmentSize());
                consumption.setMaterialConsumption(dto.getMaterialConsumption());
                return consumption;
            })
            .collect(Collectors.toList());
    }

}
