package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialRequirementDto;
import com.motiveschina.erp.application.converter.MaterialRequirementConverter;
import com.motiveschina.erp.domain.purchase.MaterialRequirementRepository;
import lombok.RequiredArgsConstructor;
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
}

