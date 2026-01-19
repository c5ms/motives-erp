package com.motiveschina.erp.domain.purchase.receipt;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialReceiptItemRepository extends DomainRepository<MaterialReceiptItem, Long> {


    @Query("SELECT item FROM MaterialReceiptItem item WHERE item.receipt.status = 'EFFECTIVE' AND item.scheduleId = :scheduleId")
    List<MaterialReceiptItem> findEffectiveByScheduleId(@Param("scheduleId") Long scheduleId);
}
