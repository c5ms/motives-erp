package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.shared.no.OrderNo;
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
public interface MaterialPurchaseContractRepository extends DomainRepository<MaterialPurchaseContract, Long> {

    Optional<MaterialPurchaseContract> findByNo(OrderNo no);

    @EntityGraph(attributePaths = {MaterialPurchaseContract.Fields.supplier, MaterialPurchaseContract.Fields.customer, MaterialPurchaseContract.Fields.contractFile, MaterialPurchaseContract.Fields.company, MaterialPurchaseContract.Fields.clause, MaterialPurchaseContract.Fields.fees})
    @NonNull
    Page<MaterialPurchaseContract> findAll(@Nullable Specification<MaterialPurchaseContract> spec, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = {MaterialPurchaseContract.Fields.supplier, MaterialPurchaseContract.Fields.customer, MaterialPurchaseContract.Fields.contractFile, MaterialPurchaseContract.Fields.company, MaterialPurchaseContract.Fields.clause, MaterialPurchaseContract.Fields.fees})
    @NonNull
    Optional<MaterialPurchaseContract> findById(@NonNull Long id);

    List<MaterialPurchaseContract> findByStatus(MaterialPurchaseContractStatus status);

    @Query("SELECT c FROM MaterialPurchaseContract c WHERE c.status = :status")
    List<MaterialPurchaseContract> findEffectiveContractsForAdvancePayment(@Param("status") MaterialPurchaseContractStatus status);

}

