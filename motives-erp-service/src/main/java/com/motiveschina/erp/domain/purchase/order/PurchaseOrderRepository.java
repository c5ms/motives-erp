package com.motiveschina.erp.domain.purchase.order;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface PurchaseOrderRepository extends DomainRepository<PurchaseOrder, Long> {

    Optional<PurchaseOrder> findByNo(OrderNo no);

    @EntityGraph(attributePaths = {PurchaseOrder.Fields.supplier, PurchaseOrder.Fields.customer, PurchaseOrder.Fields.contractFile, PurchaseOrder.Fields.company, PurchaseOrder.Fields.clause, PurchaseOrder.Fields.fees})
    @NonNull
    Page<PurchaseOrder> findAll(@Nullable Specification<PurchaseOrder> spec, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = {PurchaseOrder.Fields.supplier, PurchaseOrder.Fields.customer, PurchaseOrder.Fields.contractFile, PurchaseOrder.Fields.company, PurchaseOrder.Fields.clause, PurchaseOrder.Fields.fees})
    @NonNull
    Optional<PurchaseOrder> findById(@NonNull Long id);

    List<PurchaseOrder> findByStatus(PurchaseOrderStatus status);

    @Query("SELECT c FROM PurchaseOrder c WHERE c.status = :status")
    List<PurchaseOrder> findEffectiveContractsForAdvancePayment(@Param("status") PurchaseOrderStatus status);

}

