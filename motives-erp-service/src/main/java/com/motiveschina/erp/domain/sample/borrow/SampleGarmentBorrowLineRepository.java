package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 样衣借样明细仓储
 */
@Repository
public interface SampleGarmentBorrowLineRepository extends DomainRepository<SampleGarmentBorrowLine, Long> {

    /**
     * 根据借样单ID查询明细
     */
    List<SampleGarmentBorrowLine> findByOrderId(Long orderId);
}