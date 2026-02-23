package com.motiveschina.erp.domain.develop.usage;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SampleUsageRepository extends DomainRepository<SampleUsage, Long> {

    @Query("SELECT u FROM SampleUsage u WHERE u.id = :id")
    Optional<SampleUsage> findWithItemsById(@Param("id") Long id);
}
