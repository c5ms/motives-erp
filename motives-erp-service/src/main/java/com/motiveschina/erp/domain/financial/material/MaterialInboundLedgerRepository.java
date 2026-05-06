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

public interface MaterialInboundLedgerRepository extends DomainRepository<MaterialInboundLedger, Long> {

    Optional<MaterialInboundLedger> findByMaterialBatchId(Long materialBatchId);

    List<MaterialInboundLedger> findByPurchaseOrder_IdAndMaterialIdAndMaterialBatchIdNotNull(Long contractId, Long materialId);

    List<MaterialInboundLedger> findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(
        Long productionScheduleId, Long materialId, BigDecimal balanceQty);

    @NotNull
    @EntityGraph(attributePaths = {
        "material", "supplier", "customer", "style", "productionSchedule", "factory"
    })
    Page<MaterialInboundLedger> findAll(Specification<MaterialInboundLedger> spec, @NotNull Pageable pageable);

    @EntityGraph(attributePaths = {"transactions"})
    Optional<MaterialInboundLedger> findWithTransactionsById(Long id);
}
