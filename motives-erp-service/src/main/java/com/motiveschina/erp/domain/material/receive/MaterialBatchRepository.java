package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.domain.core.model.MaterialReceiveStatus;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface MaterialBatchRepository extends DomainRepository<MaterialBatch, Long> {

    @Modifying
    @Query("UPDATE MaterialBatch i SET i.purchaseSettlement = NULL WHERE i.purchaseSettlement.id = :settlementId")
    int clearSettlementBySettlementId(@Param("settlementId") Long settlementId);

    @Override
    @EntityGraph(attributePaths = {"purchaseSettlement", "materialReceipt", "materialReceipt.purchaseOrder", "material", "supplier"})
    Page<MaterialBatch> findAll(Specification<MaterialBatch> spec, Pageable pageable);

    @Query("select i from MaterialBatch i join i.materialReceipt r where i.purchaseOrderEntry.purchaseOrder.id = :contractId and r.status in :statuses")
    List<MaterialBatch> findByOrderIdAndReceiptStatusIn(@Param("contractId") Long contractId, @Param("statuses") List<MaterialReceiptStatus> statuses);

    /**
     * 发票登记-选择结算条目：按条目 ID 批量加载关联（结算单、收料单、物料、供应商）。
     */
    @Query("""
        select distinct i from MaterialBatch i
        join fetch i.purchaseSettlement s
        join fetch i.materialReceipt r
        join fetch r.purchaseOrder c
        left join fetch i.material m
        left join fetch i.supplier sup
        where i.id in :ids
        """)
    List<MaterialBatch> findAllByIdInWithSettlementAndReceipt(@Param("ids") Collection<Long> ids);

    @Query("SELECT i FROM MaterialBatch i " +
        "JOIN FETCH i.materialReceipt r " +
        "LEFT JOIN FETCH i.material " +
        "LEFT JOIN FETCH i.supplier " +
        "WHERE r.status = com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus.EFFECTIVE " +
        "AND i.materialShipment IS NULL " +
        "AND r.receiveStatus = com.motiveschina.erp.domain.core.model.MaterialReceiveStatus.PENDING " +
        "AND i.company.id = :sellerId " +
        "AND i.customer.id = :customerId")
    List<MaterialBatch> findItemsForShipment(
        @Param("sellerId") Long sellerId,
        @Param("customerId") Long customerId
    );

    List<MaterialBatch> findByProductionScheduleId(Long productionScheduleId);

    List<MaterialBatch> findByProductionMaterialRequestId(Long productionMaterialRequestId);

    @Query("SELECT b FROM MaterialBatch b JOIN b.materialReceipt r WHERE b.productionMaterialRequest.id = :pmrId AND r.receiveStatus = :receiveStatus")
    List<MaterialBatch> findByPmrIdAndReceiveStatus(@Param("pmrId") Long pmrId, @Param("receiveStatus") MaterialReceiveStatus receiveStatus);

    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END FROM MaterialBatch i WHERE i.productionMaterialRequest.id = :requestId")
    boolean existsByProductionMaterialRequestId(@Param("requestId") Long requestId);

    /**
     * 检查是否有收料记录使用指定物料
     * 场景：物料换算率变更校验，禁止修改已有采购记录的物料换算率
     */
    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END FROM MaterialBatch i WHERE i.material.id = :materialId")
    boolean existsByMaterialId(@Param("materialId") Long materialId);
}
