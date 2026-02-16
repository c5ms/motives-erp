package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRecordDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrder;
import com.motiveschina.erp.domain.material.develop.MaterialDevRecord;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequirement;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialDevOrderConverter {

    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    public MaterialDevOrderDto toDto(MaterialDevOrder order) {
        if (order == null) return null;
        var customerId = order.getCustomer() != null ? order.getCustomer().getId() : null;
        return modelMapper.map(order, MaterialDevOrderDto.class)
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setRequirements(toRequirementDtos(order.getRequirements()))
            .setRecords(toRecordDtos(order.getRecords()));
    }

    public MaterialDevOrderDto toSimpleDto(MaterialDevOrder order) {
        if (order == null) return null;
        var customerId = order.getCustomer() != null ? order.getCustomer().getId() : null;
        return modelMapper.map(order, MaterialDevOrderDto.class)
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
    }

    private List<MaterialDevRequirementDto> toRequirementDtos(List<MaterialDevRequirement> requirements) {
        if (requirements == null || requirements.isEmpty()) return Collections.emptyList();
        return requirements.stream().map(this::toRequirementDto).toList();
    }

    public MaterialDevRequirementDto toRequirementDto(MaterialDevRequirement req) {
        if (req == null) return null;
        return modelMapper.map(req, MaterialDevRequirementDto.class);
    }

    private List<MaterialDevRecordDto> toRecordDtos(List<MaterialDevRecord> records) {
        if (records == null || records.isEmpty()) return Collections.emptyList();
        return records.stream().map(this::toRecordDto).toList();
    }

    public MaterialDevRecordDto toRecordDto(MaterialDevRecord record) {
        if (record == null) return null;
        var supplierId = record.getSupplier() != null ? record.getSupplier().getId() : null;
        return modelMapper.map(record, MaterialDevRecordDto.class)
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
    }
}
