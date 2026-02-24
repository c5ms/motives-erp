package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CusExpRequestGoodRepository extends DomainRepository<CusExpRequestGood, Long> {

    @Query("SELECT g FROM CusExpRequestGood g WHERE g.cusExpRequest.id = :requestId ORDER BY g.elementSeq ASC, g.id ASC")
    List<CusExpRequestGood> findByCusExpRequestId(@Param("requestId") Long requestId);

    @Query("SELECT g FROM CusExpRequestGood g WHERE g.cusExpRequest.id IN :requestIds ORDER BY g.cusExpRequest.id, g.elementSeq ASC, g.id ASC")
    List<CusExpRequestGood> findByCusExpRequestIdIn(@Param("requestIds") List<Long> requestIds);

    @Query("SELECT g FROM CusExpRequestGood g WHERE g.cusExpRequest.id = :requestId AND g.bulkShipmentId IS NOT NULL ORDER BY g.elementSeq ASC, g.id ASC")
    List<CusExpRequestGood> findByCusExpRequestIdAndBulkShipmentIdNotNull(@Param("requestId") Long requestId);

    @EntityGraph(attributePaths = "cusExpRequest")
    @Query("SELECT g FROM CusExpRequestGood g WHERE g.cusExpRequest.id IN :requestIds AND g.bulkShipmentId IS NOT NULL")
    List<CusExpRequestGood> findByCusExpRequestIdInAndBulkShipmentIdNotNull(@Param("requestIds") List<Long> requestIds);
}
