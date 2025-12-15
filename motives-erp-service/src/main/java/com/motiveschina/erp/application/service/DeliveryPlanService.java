package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.DeliveryPlanQuery;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlan;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanFilter;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliveryPlanService {

    private final DeliveryPlanRepository deliveryPlanRepository;

    @Transactional(readOnly = true)
    public Page<DeliveryPlan> query(DeliveryPlanQuery query, Pageable pageable) {
        var filter = DeliveryPlanFilter.builder()
            .orderId(query.getOrderId())
            .customerId(query.getCustomerId())
            .type(query.getType())
            .status(query.getStatus())
            .build();
        return deliveryPlanRepository.query(filter, pageable);
    }
}
