package com.motiveschina.erp.domain.common.serial;

import com.motiveschina.erp.domain.shared.enums.OrderType;
import com.motiveschina.erp.framework.core.DomainRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface SerialRepository extends DomainRepository<Serial, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT sn FROM Serial sn WHERE sn.orderType = :orderType AND sn.date = :date")
    Optional<Serial> findByOrderTypeAndDateWithLock(@Param("orderType") OrderType orderType, @Param("date") LocalDate date);

}
