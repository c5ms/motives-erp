package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionMaterialReceiptItemRepository extends DomainRepository<ProductionMaterialReceiptItem, Long> {


    @Query("SELECT item FROM ProductionMaterialReceiptItem item WHERE item.receipt.status = 'EFFECTIVE' AND item.purchaseId = :purchaseId")
    List<ProductionMaterialReceiptItem> findEffectiveByPurchaseId(@Param("purchaseId") Long purchaseId);
}
