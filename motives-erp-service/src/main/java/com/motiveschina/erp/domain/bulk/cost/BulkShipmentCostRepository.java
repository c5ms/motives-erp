package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import java.util.List;
import java.util.Optional;

public interface BulkShipmentCostRepository extends DomainRepository<BulkShipmentCost, Long> {

    List<BulkShipmentCost> findByCustomerIdAndStyleId(Long customerId, Long styleId);

    @org.springframework.data.jpa.repository.Query("""
        SELECT DISTINCT c FROM BulkShipmentCost c
        LEFT JOIN FETCH c.materialCosts mc
        LEFT JOIN FETCH mc.company
        LEFT JOIN FETCH mc.supplier
        LEFT JOIN FETCH mc.bulkShipment bs
        LEFT JOIN FETCH bs.settlementCompany
        LEFT JOIN FETCH bs.paymentFactory
        LEFT JOIN FETCH bs.customer
        LEFT JOIN FETCH bs.style
        LEFT JOIN FETCH bs.productionSchedule ps
        LEFT JOIN FETCH ps.factory
        LEFT JOIN FETCH ps.bulkOrder bo
        LEFT JOIN FETCH mc.material m
        LEFT JOIN FETCH mc.receiptItem ri
        LEFT JOIN FETCH ri.receipt r
        WHERE c.id = :id
        """)
    Optional<BulkShipmentCost> findByIdWithDetails(Long id);

    @org.springframework.data.jpa.repository.Query("""
        SELECT DISTINCT c FROM BulkShipmentCost c
        LEFT JOIN FETCH c.materialCosts mc
        LEFT JOIN FETCH mc.company
        LEFT JOIN FETCH mc.supplier
        LEFT JOIN FETCH mc.bulkShipment bs
        LEFT JOIN FETCH bs.settlementCompany
        LEFT JOIN FETCH bs.paymentFactory
        LEFT JOIN FETCH bs.customer
        LEFT JOIN FETCH bs.style
        LEFT JOIN FETCH bs.productionSchedule ps
        LEFT JOIN FETCH ps.factory
        LEFT JOIN FETCH ps.bulkOrder bo
        WHERE c.id = :id
        """)
    Optional<BulkShipmentCost> findByIdForSummary(Long id);
}
