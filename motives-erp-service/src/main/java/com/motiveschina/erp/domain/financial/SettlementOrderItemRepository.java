package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementOrderItemRepository extends DomainRepository<SettlementOrderItem, Long> {

    @Query("SELECT soi FROM SettlementOrderItem soi WHERE soi.settlementOrder.id IN :orderIds")
    List<SettlementOrderItem> findByOrderIds(@Param("orderIds") List<Long> orderIds);

    @Query("SELECT soi FROM SettlementOrderItem soi WHERE soi.settlementOrder.id = :orderId AND soi.purchaseOrderItemId = :purchaseOrderItemId")
    List<SettlementOrderItem> findByOrderIdAndPurchaseOrderItemId(@Param("orderId") Long orderId, @Param("purchaseOrderItemId") Long purchaseOrderItemId);

    @Query("SELECT soi FROM SettlementOrderItem soi WHERE soi.settlementOrder.id = :orderId")
    List<SettlementOrderItem> findByOrderId(@Param("orderId") Long orderId);
}

