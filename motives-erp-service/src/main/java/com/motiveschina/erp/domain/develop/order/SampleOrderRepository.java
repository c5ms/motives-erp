package com.motiveschina.erp.domain.develop.order;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SampleOrderRepository extends DomainRepository<SampleOrder, Long> {

    @Query("SELECT o FROM SampleOrder o WHERE o.no = :no")
    Optional<SampleOrder> findByNo(@Param("no") OrderNo no);

    @Query("SELECT o FROM SampleOrder o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<SampleOrder> findByIdWithItems(@Param("id") Long id);

    @Query("SELECT o FROM SampleOrder o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<SampleOrder> findByIdWithItemsAndCharges(@Param("id") Long id);

    @Query("SELECT o FROM SampleOrder o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<SampleOrder> findByIdWithItemsAndChargesAndBoms(@Param("id") Long id);
}