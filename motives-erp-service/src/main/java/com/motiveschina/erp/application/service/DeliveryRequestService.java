package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.DeliveryRequestQuery;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequest;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestFilter;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliveryRequestService {

    private final DeliveryRequestRepository deliveryRequestRepository;

    @Transactional(readOnly = true)
    public Page<DeliveryRequest> query(DeliveryRequestQuery query, Pageable pageable) {
        var filter = DeliveryRequestFilter.builder()
            .bulkShipmentId(query.getBulkShipmentId())
            .status(query.getStatus())
            .build();
        return deliveryRequestRepository.findAll(filter.toSpec(), pageable);
    }
}
