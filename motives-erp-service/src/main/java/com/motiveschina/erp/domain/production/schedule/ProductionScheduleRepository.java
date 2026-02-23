package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionScheduleRepository extends DomainRepository<ProductionSchedule, Long> {

    @Query("SELECT s FROM ProductionSchedule s WHERE s.factory.id = :factoryId AND s.contractStatus = :contractStatus AND s.customer.id = :customerId")
    List<ProductionSchedule> findByFactoryIdAndContractStatusAndCustomerId(@Param("factoryId") Long factoryId, @Param("contractStatus") CompleteStatus contractStatus, @Param("customerId") Long customerId);

    List<ProductionSchedule> findByRequestId(@Param("planId") Long planId);

    List<ProductionSchedule> findByContractId(@Param("contractId") Long contractId);

    @Query("SELECT DISTINCT s.factory FROM ProductionSchedule s WHERE s.request.id = :requestId")
    List<Factory> findFactoryIdsByRequestId(@Param("requestId") Long requestId);

    List<ProductionSchedule> findByBulkOrderId(Long bulkOrderId);

    @Query("SELECT s FROM ProductionSchedule s WHERE s.request.id = :planId AND s.factory.id = :factoryId")
    List<ProductionSchedule> findByPlanIdAndFactoryId(@Param("planId") Long planId, @Param("factoryId") Long factoryId);

    List<ProductionSchedule> findByCustomer(Customer customer);

    List<ProductionSchedule> findByCustomerAndIsDelivered(Customer customer, boolean isDelivered);
}
