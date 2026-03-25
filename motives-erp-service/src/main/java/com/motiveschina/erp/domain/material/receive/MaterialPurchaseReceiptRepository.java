package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface MaterialPurchaseReceiptRepository extends DomainRepository<MaterialPurchaseReceipt, Long> {

    @Query("select distinct r from MaterialPurchaseReceipt r left join fetch r.items where r.id = :id")
    Optional<MaterialPurchaseReceipt> findWithItemsById(@Param("id") Long id);

    @Query("select coalesce(sum(item.receiveQty), 0) from MaterialPurchaseReceiptItem item where item.purchaseId = :purchaseId and item.receipt.status = :status")
    BigDecimal sumReceivedQty(@Param("purchaseId") Long purchaseId, @Param("status") MaterialPurchaseReceiptStatus status);

    @Query("select coalesce(sum(item.bookQty), 0) from MaterialPurchaseReceiptItem item where item.purchaseId = :purchaseId and item.receipt.status = :status")
    BigDecimal sumBookedQty(@Param("purchaseId") Long purchaseId, @Param("status") MaterialPurchaseReceiptStatus status);

    @Query("select count(item) > 0 from MaterialPurchaseReceiptItem item where item.purchaseId = :purchaseId and item.receipt.status = :status and item.isFinal = true")
    boolean existsByPurchaseIdAndStatusAndIsFinal(@Param("purchaseId") Long purchaseId, @Param("status") MaterialPurchaseReceiptStatus status);

}
