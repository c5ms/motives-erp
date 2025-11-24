package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LogisticsCompanyRepository extends DomainRepository<LogisticsCompany, Long> {
    @Query("SELECT l FROM LogisticsCompany l WHERE l.name = :name AND (:id IS NULL OR l.id != :id)")
    Optional<LogisticsCompany> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT l FROM LogisticsCompany l WHERE l.shortName = :shortName AND (:id IS NULL OR l.id != :id)")
    Optional<LogisticsCompany> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}

