package com.motiveschina.erp.domain.shipment.imp;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;

/**
 * 进口申报条目仓储
 * 定位：数据访问层
 */
public interface ImportEntryRepository extends DomainRepository<ImportEntry, Long> {

    // 查询进口单的所有申报条目
    List<ImportEntry> findByImportOrderId(Long importOrderId);

    // 查询特定电子手册料件的申报条目
    Optional<ImportEntry> findByImportOrderIdAndEmlImgId(Long importOrderId, Long emlImgId);
}