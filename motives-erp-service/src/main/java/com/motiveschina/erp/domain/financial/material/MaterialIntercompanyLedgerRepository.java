package com.motiveschina.erp.domain.financial.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MaterialIntercompanyLedgerRepository extends DomainRepository<MaterialIntercompanyLedger, Long> {

    Optional<MaterialIntercompanyLedger> findByMaterialBatchId(Long materialBatchId);

    Optional<MaterialIntercompanyLedger> findByMaterialShipmentId(Long materialShipmentId);

    List<MaterialIntercompanyLedger> findByPurchaseOrder_IdAndMaterialId(Long contractId, Long materialId);

    List<MaterialIntercompanyLedger> findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(
        Long productionScheduleId, Long materialId, BigDecimal balanceQty);

    @NotNull
    @EntityGraph(attributePaths = {
        "material", "supplier", "customer", "style", "factory", "seller", "buyer"
    })
    Page<MaterialIntercompanyLedger> findAll(Specification<MaterialIntercompanyLedger> spec, @NotNull Pageable pageable);

    @EntityGraph(attributePaths = {"transactions"})
    Optional<MaterialIntercompanyLedger> findWithTransactionsById(Long id);
}
