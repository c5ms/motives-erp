package com.motiveschina.erp.domain.develop.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SampleOrderItemRepository extends DomainRepository<SampleOrderItem, Long> {

    @Query("SELECT i.sampleOrder.id FROM SampleOrderItem i WHERE i.id = :itemId")
    Long findSampleOrderIdByItemId(@Param("itemId") Long itemId);
}
