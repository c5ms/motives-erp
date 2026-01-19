package com.motiveschina.erp.domain.purchase.contract;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;


@Repository
public interface PurchaseContractRepository extends DomainRepository<PurchaseContract, Long> {

    @NotNull
    @EntityGraph(value = PurchaseContract.GRAPH_WITH_ITEMS, type = EntityGraph.EntityGraphType.LOAD)
    Page<PurchaseContract> findAll(@Nullable Specification<PurchaseContract> spec, @NotNull Pageable pageable);

    @EntityGraph(value = PurchaseContract.GRAPH_WITH_ITEMS, type = EntityGraph.EntityGraphType.LOAD)
    java.util.Optional<PurchaseContract> findById(Long id);
}

