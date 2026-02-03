package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRecordDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrder;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrderRepository;
import com.motiveschina.erp.domain.material.develop.MaterialDevRecord;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequirement;
import com.motiveschina.erp.domain.shared.no.No;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialDevOrderConverter {

    private final MaterialDevOrderRepository materialDevOrderRepository;
    private final CustomerConverter customerConverter;
    private final SupplierConverter supplierConverter;

    public Optional<MaterialDevOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialDevOrderRepository.findByIdWithRequirements(id)
            .map(order -> {
                materialDevOrderRepository.findByIdWithRecords(id);
                return toDto(order);
            });
    }

    public Optional<MaterialDevOrderDto> toDtoByNo(No no) {
        return materialDevOrderRepository.findByNo(no)
            .map(order -> {
                if (order.getId() != null) {
                    materialDevOrderRepository.findByIdWithRequirements(order.getId());
                    materialDevOrderRepository.findByIdWithRecords(order.getId());
                }
                return toDto(order);
            });
    }

    public MaterialDevOrderDto toDto(MaterialDevOrder order) {
        if (order == null) {
            return null;
        }
        return MaterialDevOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .category(order.getCategory())
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .styleNo(order.getStyleNo())
            .season(order.getSeason())
            .remark(order.getRemark())
            .status(order.getStatus())
            .acceptedAt(order.getAcceptedAt())
            .completedAt(order.getCompletedAt())
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .requirements(toRequirementDtos(order.getRequirements()))
            .records(toRecordDtos(order.getRecords()))
            .build();
    }

    public MaterialDevOrderDto toSimpleDto(MaterialDevOrder order) {
        if (order == null) {
            return null;
        }
        return MaterialDevOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .category(order.getCategory())
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .styleNo(order.getStyleNo())
            .season(order.getSeason())
            .remark(order.getRemark())
            .status(order.getStatus())
            .acceptedAt(order.getAcceptedAt())
            .completedAt(order.getCompletedAt())
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .build();
    }

    private List<MaterialDevRequirementDto> toRequirementDtos(List<MaterialDevRequirement> requirements) {
        if (requirements == null || requirements.isEmpty()) {
            return Collections.emptyList();
        }
        return requirements.stream().map(this::toRequirementDto).collect(Collectors.toList());
    }

    public MaterialDevRequirementDto toRequirementDto(MaterialDevRequirement req) {
        if (req == null) {
            return null;
        }
        return MaterialDevRequirementDto.builder()
            .id(req.getId())
            .garmentStyle(req.getGarmentStyle())
            .usePart(req.getUsePart())
            .factoryCountryRegion(req.getFactoryCountryRegion())
            .qualityRequirement(req.getQualityRequirement())
            .priceRequirement(req.getPriceRequirement())
            .colorRequirement(req.getColorRequirement())
            .quantityRequirement(req.getQuantityRequirement())
            .unit(req.getUnit())
            .deliveryRequirement(req.getDeliveryRequirement())
            .inspectionRequirement(req.getInspectionRequirement())
            .garmentPostProcess(req.getGarmentPostProcess())
            .otherRequirement(req.getOtherRequirement())
            .build();
    }

    private List<MaterialDevRecordDto> toRecordDtos(List<MaterialDevRecord> records) {
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.stream().map(this::toRecordDto).collect(Collectors.toList());
    }

    public MaterialDevRecordDto toRecordDto(MaterialDevRecord record) {
        if (record == null) {
            return null;
        }
        return MaterialDevRecordDto.builder()
            .id(record.getId())
            .supplierId(record.getSupplier() != null ? record.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(record.getSupplier() != null ? record.getSupplier().getId() : null).orElse(null))
            .devCategory(record.getDevCategory())
            .situationRemark(record.getSituationRemark())
            .build();
    }
}
