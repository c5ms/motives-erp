package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface MaterialPurchaseReceiptItemRepository extends DomainRepository<MaterialPurchaseReceiptItem, Long> {

    @Modifying
    @Query("UPDATE MaterialPurchaseReceiptItem i SET i.settlement = NULL WHERE i.settlement.id = :settlementId")
    int clearSettlementBySettlementId(@Param("settlementId") Long settlementId);

    @Override
    @EntityGraph(attributePaths = {"settlement", "receipt", "receipt.contract", "material", "supplier"})
    Page<MaterialPurchaseReceiptItem> findAll(Specification<MaterialPurchaseReceiptItem> spec, Pageable pageable);

    @Query("select i from MaterialPurchaseReceiptItem i join i.receipt r where i.contractEntry.contract.id = :contractId and r.status in :statuses")
    List<MaterialPurchaseReceiptItem> findByContractIdAndReceiptStatusIn(@Param("contractId") Long contractId, @Param("statuses") List<MaterialPurchaseReceiptStatus> statuses);

    /**
     * 发票登记-选择结算条目：按条目 ID 批量加载关联（结算单、收料单、物料、供应商）。
     */
    @Query("""
        select distinct i from MaterialPurchaseReceiptItem i
        join fetch i.settlement s
        join fetch i.receipt r
        join fetch r.contract c
        left join fetch i.material m
        left join fetch i.supplier sup
        where i.id in :ids
        """)
    List<MaterialPurchaseReceiptItem> findAllByIdInWithSettlementAndReceipt(@Param("ids") Collection<Long> ids);
    @Query("SELECT i FROM MaterialPurchaseReceiptItem i " +
           "JOIN FETCH i.receipt r " +
           "JOIN FETCH i.contractEntry ce " +
           "JOIN FETCH ce.contract c " +
           "LEFT JOIN FETCH i.material " +
           "LEFT JOIN FETCH i.supplier " +
           "WHERE r.status = :status " +
           "AND i.materialShipment IS NULL " +
           "AND c.company.id = :sellerId")
    List<MaterialPurchaseReceiptItem> findItemsForShipment(@Param("status") MaterialPurchaseReceiptStatus status, @Param("sellerId") Long sellerId);

    List<MaterialPurchaseReceiptItem> findByProductionScheduleId(Long productionScheduleId);
    List<MaterialPurchaseReceiptItem> findByProductionMaterialRequestId(Long productionMaterialRequestId);

    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END FROM MaterialPurchaseReceiptItem i WHERE i.productionMaterialRequest.id = :requestId")
    boolean existsByProductionMaterialRequestId(@Param("requestId") Long requestId);
}
