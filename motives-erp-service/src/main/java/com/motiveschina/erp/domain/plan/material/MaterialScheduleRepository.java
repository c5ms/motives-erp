package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.plan.material.support.ContractPending;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialScheduleRepository extends DomainRepository<MaterialSchedule, Long> {

    List<MaterialSchedule> findBySupplierIdAndContractIdIsNull(@Param("supplierId") Long supplierId);

    List<MaterialSchedule> findByPlanId(Long planId);

    long countByBulkMaterialId(Long bulkMaterialId);

    boolean existsByBulkOrderId(Long bulkOrderId);

    boolean existsByBulkMaterialId(Long bulkMaterialId);

    List<MaterialSchedule> findByContractId(Long contractId);

    @Query("""
                SELECT
                	schedule.supplier AS supplier,
                	schedule.currency as currency,
                	schedule.purpose as purpose,
                	mat.category as category,
                	mat.source as source
                FROM
                	MaterialSchedule schedule
                	LEFT JOIN Material mat ON mat.id=schedule.material.id
                WHERE
                	schedule.contractId IS NULL
                GROUP BY
                	schedule.supplier.id,
                	schedule.currency,
                	schedule.purpose,
                	mat.category,
                	mat.source
        """)
    List<ContractPending> listContractPending();

    List<MaterialSchedule> findByReceiveFactoryIdAndStatus(@Param("receiveFactoryId") Long receiveFactoryId, @Param("status") MaterialScheduleStatus status);
}
