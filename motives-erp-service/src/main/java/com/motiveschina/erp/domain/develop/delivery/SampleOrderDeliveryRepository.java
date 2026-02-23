package com.motiveschina.erp.domain.develop.delivery;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SampleOrderDeliveryRepository extends DomainRepository<SampleOrderDelivery, Long> {

    @Query("SELECT d FROM SampleOrderDelivery d WHERE d.no = :no")
    Optional<SampleOrderDelivery> findByNo(@Param("no") OrderNo no);

    @Query("SELECT d FROM SampleOrderDelivery d WHERE d.sampleOrder.id = :orderId")
    List<SampleOrderDelivery> findBySampleOrderId(@Param("orderId") Long orderId);
}
