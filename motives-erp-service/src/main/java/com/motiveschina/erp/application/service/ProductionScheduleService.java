package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.ProductionScheduleQuery;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleFilter;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductionScheduleService {

    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(readOnly = true)
    public Page<ProductionSchedule> query(ProductionScheduleQuery query, Pageable pageable) {
        var filter = ProductionScheduleFilter.builder()
            .factoryId(query.getFactoryId())
            .salesOrderId(query.getSalesOrderId())
            .status(query.getStatus())
            .contracted(query.getContracted())
            .contractId(query.getContractId())
            .build();
        return productionScheduleRepository.query(filter, pageable);
    }
}
