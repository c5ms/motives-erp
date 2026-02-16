package com.motiveschina.erp.domain.sample.order;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SampleOrderRepository extends DomainRepository<SampleOrder, Long> {

    @Query("SELECT o FROM SampleOrder o WHERE o.no = :no")
    Optional<SampleOrder> findByNo(@Param("no") OrderNo no);

    @EntityGraph(value = SampleOrder.GRAPH_WITH_ITEMS, type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT o FROM SampleOrder o WHERE o.id = :id")
    Optional<SampleOrder> findByIdWithItems(@Param("id") Long id);
}
