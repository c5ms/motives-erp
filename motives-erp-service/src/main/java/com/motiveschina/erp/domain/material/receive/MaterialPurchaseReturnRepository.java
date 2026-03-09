package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface MaterialPurchaseReturnRepository extends DomainRepository<MaterialPurchaseReturn, Long> {

    @Query("select r from MaterialPurchaseReturn r left join fetch r.items where r.id = :id")
    Optional<MaterialPurchaseReturn> findByIdWithItems(@Param("id") Long id);

    @Query("select count(item) > 0 from MaterialPurchaseReturnItem item where item.purchaseId = :purchaseId")
    boolean existsByPurchaseId(@Param("purchaseId") Long purchaseId);

    @Query("select coalesce(sum(item.returnQty), 0) from MaterialPurchaseReturnItem item where item.purchaseId = :purchaseId and item.materialPurchaseReturn.status = :status")
    BigDecimal sumReturnedQty(@Param("purchaseId") Long purchaseId, @Param("status") MaterialPurchaseReturnStatus status);

    @Query("select coalesce(sum(item.returnQty), 0) from MaterialPurchaseReturnItem item where item.receiptItemId = :receiptItemId and item.materialPurchaseReturn.status = :status")
    BigDecimal sumReturnedQtyByReceiptItemId(@Param("receiptItemId") Long receiptItemId, @Param("status") MaterialPurchaseReturnStatus status);

    boolean existsByReceiptId(Long receiptId);
}
