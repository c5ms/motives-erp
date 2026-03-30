package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionScheduleItemRepository extends DomainRepository<ProductionScheduleItem, Long> {

    @Query("SELECT i FROM ProductionScheduleItem i WHERE i.schedule.id = :scheduleId AND i.bulkOrderItem.size = :size AND i.bulkOrderItem.color = :color")
    Optional<ProductionScheduleItem> findByScheduleIdAndSizeAndColor(@Param("scheduleId") Long scheduleId, @Param("size") String size, @Param("color") String color);

}