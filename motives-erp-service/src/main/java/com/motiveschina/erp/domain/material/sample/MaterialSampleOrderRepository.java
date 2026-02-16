package com.motiveschina.erp.domain.material.sample;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialSampleOrderRepository extends DomainRepository<MaterialSampleOrder, Long> {

    @Query("SELECT o FROM MaterialSampleOrder o WHERE o.no = :no")
    Optional<MaterialSampleOrder> findByNo(@Param("no") OrderNo no);

    @Query("SELECT o FROM MaterialSampleOrder o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<MaterialSampleOrder> findByIdWithItems(@Param("id") Long id);
}
