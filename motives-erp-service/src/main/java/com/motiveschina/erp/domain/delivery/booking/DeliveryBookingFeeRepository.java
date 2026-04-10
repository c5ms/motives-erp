package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryBookingFeeRepository extends DomainRepository<DeliveryBookingFee, Long> {

    List<DeliveryBookingFee> findByDeliveryBookingId(Long bookingId);

    List<DeliveryBookingFee> findByDeliveryBookingIdIn(List<Long> bookingIds);
}
