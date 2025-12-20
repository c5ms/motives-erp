package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ThirdCompanyRepository extends DomainRepository<ThirdCompany, Long> {
    @Query("SELECT t FROM ThirdCompany t WHERE t.name = :name AND (:id IS NULL OR t.id != :id)")
    Optional<ThirdCompany> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT t FROM ThirdCompany t WHERE t.shortName = :shortName AND (:id IS NULL OR t.id != :id)")
    Optional<ThirdCompany> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}
