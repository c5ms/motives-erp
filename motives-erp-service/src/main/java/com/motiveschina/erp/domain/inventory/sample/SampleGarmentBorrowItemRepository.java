package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 借样明细仓储接口
 */
@Repository
public interface SampleGarmentBorrowItemRepository extends DomainRepository<SampleGarmentBorrowItem, Long> {

    List<SampleGarmentBorrowItem> findByBorrowId(Long borrowId);
}