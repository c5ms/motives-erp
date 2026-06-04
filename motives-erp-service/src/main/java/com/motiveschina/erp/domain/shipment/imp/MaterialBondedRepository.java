package com.motiveschina.erp.domain.shipment.imp;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

/**
 * 保税物料仓储
 * 定位：数据访问层
 */
public interface MaterialBondedRepository extends DomainRepository<MaterialBonded, Long> {

    List<MaterialBonded> findByMaterialImportId(Long materialImportId);
}