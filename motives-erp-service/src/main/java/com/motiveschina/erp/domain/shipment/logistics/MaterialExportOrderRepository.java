package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialExportOrderRepository extends DomainRepository<MaterialExportOrder, Long> {

    Optional<MaterialExportOrder> findByNo(OrderNo no);

    @EntityGraph(attributePaths = {"buyerCustomer", "buyerCompany", "buyerFactory", "consigneeCustomer", "consigneeFactory", "booking"})
    Optional<MaterialExportOrder> findById(Long id);

    List<MaterialExportOrder> findByBookingId(Long bookingId);
}
