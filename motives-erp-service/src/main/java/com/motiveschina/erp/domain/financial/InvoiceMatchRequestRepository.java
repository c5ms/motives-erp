package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvoiceMatchRequestRepository extends DomainRepository<InvoiceMatchRequest, Long> {

    @Query("select distinct r from InvoiceMatchRequest r left join fetch r.items where r.id = :id")
    Optional<InvoiceMatchRequest> findWithItemsById(@Param("id") Long id);
}
