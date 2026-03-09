package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionScheduleRepository extends DomainRepository<ProductionSchedule, Long> {

    @Query("SELECT s FROM ProductionSchedule s WHERE s.factory.id = :factoryId AND s.customer.id = :customerId AND s.contract IS NULL")
    List<ProductionSchedule> findAvailableForContract(@Param("factoryId") Long factoryId, @Param("customerId") Long customerId);

    List<ProductionSchedule> findByBulkOrderId(@Param("bulkOrderId") Long bulkOrderId);

    List<ProductionSchedule> findByContractId(@Param("contractId") Long contractId);

    List<ProductionSchedule> findByCustomerAndDeliveryStatus(Customer customer, CompleteStatus deliveryStatus);

    List<ProductionSchedule> findByDeliveryStatusNot(CompleteStatus deliveryStatus);
}
