package com.motiveschina.erp.domain.shipment.imp;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

/**
 * 物料进口仓储
 * 定位：数据访问层
 */
public interface MaterialImportRepository extends DomainRepository<MaterialImport, Long> {

    List<MaterialImport> findByImportOrderId(Long importOrderId);
}