package com.motiveschina.erp.domain.inventory.transfer;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialTransferScheduleRepository extends DomainRepository<MaterialTransferSchedule, Long> {

    List<MaterialTransferSchedule> findByRequestId(Long planId);

    long countByBulkMaterialId(Long bulkMaterialId);

    List<MaterialTransferSchedule> findByStockTransferOrder_Id(Long stockTransferOrderId);

    /**
     * 未关联到任何库存v2调拨单的调拨计划
     */
    List<MaterialTransferSchedule> findByStockTransferOrderIsNull();

    /**
     * 未关联调拨单且调出/调入工厂匹配的可加入计划
     */
    List<MaterialTransferSchedule> findByStockTransferOrderIsNullAndOriginalFactory_IdAndReceiveFactory_Id(Long originalFactoryId, Long receiveFactoryId);

    /**
     * 未关联调拨单且调出工厂匹配（收料工厂可为空）
     */
    List<MaterialTransferSchedule> findByStockTransferOrderIsNullAndOriginalFactory_Id(Long originalFactoryId);

    /**
     * 查询指定产线物料需求在特定状态下的调拨计划
     */
    List<MaterialTransferSchedule> findByProductionMaterialRequestIdAndTransferStatus(Long productionMaterialRequestId, MaterialTransferScheduleStatus transferStatus);

    /**
     * 查询指定产线物料需求的所有调拨计划（不限状态）
     */
    List<MaterialTransferSchedule> findByProductionMaterialRequestId(Long productionMaterialRequestId);

}
