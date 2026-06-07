package com.motiveschina.erp.domain.shipment.material;

import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 保税物料仓储
 * 定位：数据访问层
 */
public interface MaterialBondedRepository extends DomainRepository<MaterialBonded, Long> {

    List<MaterialBonded> findByMaterialImportId(Long materialImportId);

    // 公式：SUM(已完成进口单的保税数量) 按手册项号分组
    @Query("SELECT b.emlImgNo, COALESCE(SUM(b.bondedQty), 0) FROM MaterialBonded b " +
        "JOIN b.materialImport mi " +
        "JOIN mi.materialImportOrder o " +
        "WHERE b.emlHead.id = :handbookId AND o.status = 'COMPLETED' " +
        "GROUP BY b.emlImgNo")
    List<Object[]> sumBondedQtyGroupByEmlImgNo(@Param("handbookId") Long handbookId);

    // 找进口单涉及的所有手册
    @Query("SELECT DISTINCT b.emlHead FROM MaterialBonded b " +
        "JOIN b.materialImport mi " +
        "JOIN mi.materialImportOrder o " +
        "WHERE o.id = :orderId AND b.emlHead IS NOT NULL")
    List<SasNptsEmlHead> findDistinctEmlHeadsByImportOrderId(@Param("orderId") Long orderId);
}
