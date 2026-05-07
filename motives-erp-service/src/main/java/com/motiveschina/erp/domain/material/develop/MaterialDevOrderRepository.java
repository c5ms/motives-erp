package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialDevOrderRepository extends DomainRepository<MaterialDevOrder, Long> {

    @Query("SELECT o FROM MaterialDevOrder o WHERE o.no = :no")
    Optional<MaterialDevOrder> findByNo(@Param("no") OrderNo no);

    @Query("SELECT o FROM MaterialDevOrder o LEFT JOIN FETCH o.requirements LEFT JOIN FETCH o.customer WHERE o.id = :id")
    Optional<MaterialDevOrder> findByIdWithRequirements(@Param("id") Long id);

    @Query("SELECT o FROM MaterialDevOrder o LEFT JOIN FETCH o.details WHERE o.id = :id")
    Optional<MaterialDevOrder> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT o FROM MaterialDevOrder o LEFT JOIN FETCH o.details d LEFT JOIN FETCH d.material WHERE o.id = :id")
    Optional<MaterialDevOrder> findByIdWithDetailsAndMaterial(@Param("id") Long id);
}
