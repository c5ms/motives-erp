package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementRequestOrderItemRepository extends DomainRepository<SettlementRequestOrderItem, Long> {

    @Query("SELECT soi FROM SettlementRequestOrderItem soi WHERE soi.settlementRequestOrder.id IN :orderIds")
    List<SettlementRequestOrderItem> findByOrderIds(@Param("orderIds") List<Long> orderIds);

    @Query("SELECT soi FROM SettlementRequestOrderItem soi WHERE soi.settlementRequestOrder.id = :orderId AND soi.purchaseItemId = :purchaseItemId")
    List<SettlementRequestOrderItem> findByOrderIdAndPurchaseItemId(@Param("orderId") Long orderId, @Param("purchaseItemId") Long purchaseItemId);

    @Query("SELECT soi FROM SettlementRequestOrderItem soi WHERE soi.settlementRequestOrder.id = :orderId")
    List<SettlementRequestOrderItem> findByOrderId(@Param("orderId") Long orderId);
}
