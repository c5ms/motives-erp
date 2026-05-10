package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 样衣借样单仓储接口
 */
@Repository
public interface SampleGarmentBorrowRepository extends DomainRepository<SampleGarmentBorrow, Long> {

    /**
     * 根据样衣库存ID查询借样记录
     */
    @Query("SELECT b FROM SampleGarmentBorrow b JOIN SampleGarmentBorrowItem i ON b.id = i.borrow.id WHERE i.stock.id = :stockId ORDER BY b.id DESC")
    List<SampleGarmentBorrow> findByStockId(@Param("stockId") Long stockId);
}