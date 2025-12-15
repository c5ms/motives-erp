package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.MaterialPlanQuery;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanFilter;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaterialPlanService {

    private final MaterialPlanRepository materialPlanRepository;

    @Transactional(readOnly = true)
    public Page<MaterialPlan> query(MaterialPlanQuery query, Pageable pageable) {
        var filter = MaterialPlanFilter.builder()
            .customerId(query.getCustomerId())
            .type(query.getType())
            .status(query.getStatus())
            .styleNo(query.getStyleNo())
            .materialName(query.getMaterialName())
            .build();
        return materialPlanRepository.query(filter, pageable);
    }
}
