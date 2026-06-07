package com.motiveschina.erp.domain.shipment.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 物料进口仓储
 * 定位：数据访问层
 */
public interface MaterialImportRepository extends DomainRepository<MaterialImport, Long>,
    JpaSpecificationExecutor<MaterialImport> {

    List<MaterialImport> findByMaterialImportOrderId(Long importOrderId);

    /**
     * 查询可复出口的进口物料（已完成进口且未全部复出口）
     * 返回: [materialImportId, importOrderNo, materialCode, materialName, supplierShortName, importQty, reExportedQty]
     */
    @Query("SELECT mi.id, io.no, mi.material.code, mi.material.invoiceName, mi.supplier.shortName, " +
           "mi.importQty, COALESCE(SUM(ms.exportQuantity), 0) " +
           "FROM MaterialImport mi " +
           "JOIN mi.materialImportOrder io " +
           "LEFT JOIN MaterialExport ms ON ms.materialImport = mi " +
           "WHERE io.status = 'COMPLETED' " +
           "GROUP BY mi.id, io.no, mi.material.code, mi.material.invoiceName, mi.supplier.shortName, mi.importQty " +
           "HAVING mi.importQty > COALESCE(SUM(ms.exportQuantity), 0)")
    List<Object[]> findAvailableForReExport();

    /**
     * 查询指定进口物料已复出口总量
     */
    @Query("SELECT COALESCE(SUM(ms.exportQuantity), 0) FROM MaterialExport ms WHERE ms.materialImport.id = :materialImportId")
    java.math.BigDecimal sumReExportedQtyByMaterialImportId(@Param("materialImportId") Long materialImportId);

    /**
     * 批量查询已复出口数量
     * 返回: [materialImportId, SUM(exportQuantity)]
     */
    @Query("SELECT ms.materialImport.id, COALESCE(SUM(ms.exportQuantity), 0) FROM MaterialExport ms " +
           "WHERE ms.materialImport.id IN :materialImportIds GROUP BY ms.materialImport.id")
    List<Object[]> sumReExportedQtyByMaterialImportIds(@Param("materialImportIds") List<Long> materialImportIds);
}
