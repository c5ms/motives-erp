package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.ProductionMaterialReturnAction;
import com.motiveschina.erp.application.model.dto.MaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.production.material.MaterialConsumption;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionMaterialReturnConverter {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final ModelMapper modelMapper;
    private final ActionManager actionManager;

    public ProductionMaterialReturnDto toDto(ProductionMaterialReturn returnDoc) {
        if (returnDoc == null) return null;
        return new ProductionMaterialReturnDto()
            .setId(returnDoc.getId())
            .setVersion(returnDoc.getVersion())
            .setNo(returnDoc.getNo())
            .setFactoryId(returnDoc.getFactory() != null ? returnDoc.getFactory().getId() : null)
            .setFactory(Optional.ofNullable(returnDoc.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setShipmentCount(bulkShipmentRepository.findByMaterialReturnId(returnDoc.getId()).size())
            .setCreateAt(returnDoc.getCreateAt())
            .setUpdateAt(returnDoc.getUpdateAt())
            .setStatus(returnDoc.getStatus())
            .setAction(actionManager.getPermission(returnDoc, ProductionMaterialReturnAction.class));
    }

    public MaterialRequestDto toRequestDto(MaterialRequest request) {
        if (request == null) return null;
        return new MaterialRequestDto()
            .setId(request.getId())
            .setMaterialId(request.getMaterial() != null ? request.getMaterial().getId() : null)
            .setMaterial(Optional.ofNullable(request.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setProductionDemandQty(request.getProductionDemandQty())
            .setReceivedQty(request.getReceivedQty())
            .setRemainingQty(request.getRemainingQty())
            .setPurpose(request.getBulkMaterial() != null ? request.getBulkMaterial().getPurpose() : null)
            .setProductionConsumption(request.getBulkMaterial() != null ? request.getBulkMaterial().getProductionConsumption() : null);
    }

    public MaterialConsumptionDto toConsumptionDto(MaterialConsumption line) {
        if (line == null) return null;
        return new MaterialConsumptionDto()
            .setId(line.getId())
            .setMaterialRequestId(line.getMaterialRequest() != null ? line.getMaterialRequest().getId() : null)
            .setMaterialId(line.getMaterial() != null ? line.getMaterial().getId() : null)
            .setMaterial(line.getMaterial() != null ? modelMapper.map(line.getMaterial(), MaterialVo.class) : null)
            .setPurpose(line.getMaterialRequest() != null && line.getMaterialRequest().getBulkMaterial() != null
                ? line.getMaterialRequest().getBulkMaterial().getPurpose() : null)
            .setReceivedQty(line.getReceivedQty())
            .setExpectedConsumeQty(line.getExpectedConsumeQty())
            .setExpectedRemainQty(line.getExpectedRemainQty())
            .setActualRemainQty(line.getActualRemainQty())
            .setActualConsumeQty(line.getActualConsumeQty())
            .setBusinessRemark(line.getBusinessRemark())
            .setFactoryRemark(line.getFactoryRemark())
            .setProductionConsumption(line.getProductionConsumption());
    }
}
