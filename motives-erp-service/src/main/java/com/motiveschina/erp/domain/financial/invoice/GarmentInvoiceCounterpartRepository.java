package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GarmentInvoiceCounterpartRepository extends DomainRepository<GarmentInvoiceCounterpart, Long> {

    Optional<GarmentInvoiceCounterpart> findByShipmentId(Long shipmentId);

    boolean existsByShipmentId(Long shipmentId);

    @Query("SELECT c FROM GarmentInvoiceCounterpart c " +
           "LEFT JOIN FETCH c.items i " +
           "LEFT JOIN FETCH i.material " +
           "LEFT JOIN FETCH i.supplier " +
           "LEFT JOIN FETCH i.factory " +
           "LEFT JOIN FETCH i.company " +
           "WHERE c.id = :id")
    Optional<GarmentInvoiceCounterpart> findByIdWithItems(@Param("id") Long id);

    @Query("SELECT c FROM GarmentInvoiceCounterpart c " +
           "LEFT JOIN FETCH c.shipment s " +
           "LEFT JOIN FETCH s.outboundFactory " +
           "LEFT JOIN FETCH s.customer " +
           "LEFT JOIN FETCH s.style " +
           "LEFT JOIN FETCH c.company " +
           "LEFT JOIN FETCH c.items i " +
           "LEFT JOIN FETCH i.material " +
           "LEFT JOIN FETCH i.supplier " +
           "LEFT JOIN FETCH i.factory " +
           "LEFT JOIN FETCH i.company " +
           "WHERE c.id = :id")
    Optional<GarmentInvoiceCounterpart> findByIdWithDetails(@Param("id") Long id);

    List<GarmentInvoiceCounterpart> findByStatus(GarmentInvoiceCounterpartStatus status);
}
