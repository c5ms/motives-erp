package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 样衣借样单仓储
 */
@Repository
public interface SampleGarmentBorrowOrderRepository extends DomainRepository<SampleGarmentBorrowOrder, Long> {

    /**
     * 根据库存ID查询借样单
     */
    @Query("SELECT b FROM SampleGarmentBorrowOrder b JOIN SampleGarmentBorrowLine l ON b.id = l.order.id WHERE l.stock.id = :stockId ORDER BY b.id DESC")
    List<SampleGarmentBorrowOrder> findByStockId(@Param("stockId") Long stockId);
}