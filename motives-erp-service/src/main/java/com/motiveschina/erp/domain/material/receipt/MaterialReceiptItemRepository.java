package com.motiveschina.erp.domain.material.receipt;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialReceiptItemRepository extends DomainRepository<MaterialReceiptItem, Long> {


    @Query("SELECT item FROM MaterialReceiptItem item WHERE item.receipt.status = 'EFFECTIVE' AND item.purchaseId = :purchaseId")
    List<MaterialReceiptItem> findEffectiveByPurchaseId(@Param("purchaseId") Long purchaseId);
}
