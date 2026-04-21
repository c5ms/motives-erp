package com.motiveschina.erp.domain.ledger;

import com.motiveschina.erp.framework.core.DomainRepository;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MaterialLedgerRepository extends DomainRepository<MaterialLedger, Long> {

    Optional<MaterialLedger> findByReceiptItemId(Long receiptItemId);

    List<MaterialLedger> findByDeliveryBookingId(Long deliveryBookingId);

    List<MaterialLedger> findByContractIdAndMaterialIdAndDeliveryBookingIdNotNull(Long contractId, Long materialId);

    List<MaterialLedger> findByContractIdAndMaterialIdAndReceiptItemIdNotNull(Long contractId, Long materialId);

    List<MaterialLedger> findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(
        Long productionScheduleId, Long materialId, BigDecimal balanceQty);

    @NotNull
    @EntityGraph(attributePaths = {
        "material", "supplier", "customer", "style", "productionSchedule", "factory"
    })
    Page<MaterialLedger> findAll(Specification<MaterialLedger> spec, @NotNull Pageable pageable);

    @EntityGraph(attributePaths = {"transactions"})
    Optional<MaterialLedger> findWithTransactionsById(Long id);
}
