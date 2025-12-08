package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialRequirementDto;
import com.motiveschina.erp.application.model.query.MaterialRequirementQuery;
import com.motiveschina.erp.application.converter.MaterialRequirementConverter;
import com.motiveschina.erp.domain.purchase.MaterialRequirement;
import com.motiveschina.erp.domain.purchase.MaterialRequirementFilter;
import com.motiveschina.erp.domain.purchase.MaterialRequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialRequirementService {

    private final MaterialRequirementRepository materialRequirementRepository;
    private final MaterialRequirementConverter materialRequirementConverter;

    @Transactional(readOnly = true)
    public List<MaterialRequirementDto> listByExecution(Long executionId) {
        var requirements = materialRequirementRepository.findByExecutionId(executionId);
        return materialRequirementConverter.toDtos(requirements);
    }

    @Transactional(readOnly = true)
    public Page<MaterialRequirement> query(MaterialRequirementQuery query, Pageable pageable) {
        var filter = MaterialRequirementFilter.builder()
            .orderNo(query.getOrderNo())
            .customerOrderNo(query.getCustomerOrderNo())
            .styleNo(query.getStyleNo())
            .materialCategory(query.getMaterialCategory())
            .materialName(query.getMaterialName())
            .customerId(query.getCustomerId())
            .status(query.getStatus())
            .build();
        return materialRequirementRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<MaterialRequirement> list(MaterialRequirementQuery query, Sort sort) {
        var filter = MaterialRequirementFilter.builder()
            .orderNo(query.getOrderNo())
            .customerOrderNo(query.getCustomerOrderNo())
            .styleNo(query.getStyleNo())
            .materialCategory(query.getMaterialCategory())
            .materialName(query.getMaterialName())
            .customerId(query.getCustomerId())
            .status(query.getStatus())
            .build();
        return materialRequirementRepository.query(filter, sort);
    }
}

