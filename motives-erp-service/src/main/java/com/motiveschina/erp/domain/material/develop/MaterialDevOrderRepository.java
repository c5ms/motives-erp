package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainRepository;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialDevOrderRepository extends DomainRepository<MaterialDevOrder, Long> {

    @EntityGraph(value = MaterialDevOrder.GRAPH_WITH_DETAILS, type = EntityGraph.EntityGraphType.LOAD)
    @Override
    @NonNull
    Page<MaterialDevOrder> findAll(@Nullable org.springframework.data.jpa.domain.Specification<MaterialDevOrder> spec, @NonNull Pageable pageable);

    @Query("SELECT o FROM MaterialDevOrder o WHERE o.no = :no")
    Optional<MaterialDevOrder> findByNo(@Param("no") No no);

    @Query("SELECT o FROM MaterialDevOrder o LEFT JOIN FETCH o.requirements LEFT JOIN FETCH o.plans LEFT JOIN FETCH o.customer WHERE o.id = :id")
    Optional<MaterialDevOrder> findByIdWithDetails(@Param("id") Long id);
}
