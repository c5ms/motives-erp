package com.motiveschina.erp.domain.develop.receive;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SampleOrderReceiptRepository extends DomainRepository<SampleOrderReceipt, Long> {

    @Query("SELECT r FROM SampleOrderReceipt r WHERE r.sampleOrder.id = :orderId ORDER BY r.id DESC")
    List<SampleOrderReceipt> findBySampleOrderId(@Param("orderId") Long orderId);
}
