package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface DeliveryBookingFileRepository extends DomainRepository<DeliveryBookingFile, Long> {

    List<DeliveryBookingFile> findByDeliveryBookingId(Long deliveryBookingId);
}
