package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface MaterialPurchaseContractRepository extends DomainRepository<MaterialPurchaseContract, Long> {

    Optional<MaterialPurchaseContract> findByNo(OrderNo no);

    @NotNull
    @EntityGraph(value = MaterialPurchaseContract.GRAPH_WITH_ITEMS, type = EntityGraph.EntityGraphType.LOAD)
    Page<MaterialPurchaseContract> findAll(@Nullable Specification<MaterialPurchaseContract> spec, @NotNull Pageable pageable);

    @EntityGraph(value = MaterialPurchaseContract.GRAPH_WITH_ITEMS, type = EntityGraph.EntityGraphType.LOAD)
    java.util.Optional<MaterialPurchaseContract> findById(Long id);
}

