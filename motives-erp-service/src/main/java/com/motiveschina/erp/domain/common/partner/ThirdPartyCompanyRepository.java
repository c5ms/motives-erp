package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ThirdPartyCompanyRepository extends DomainRepository<ThirdPartyCompany, Long> {
    @Query("SELECT t FROM ThirdPartyCompany t WHERE t.name = :name AND (:id IS NULL OR t.id != :id)")
    Optional<ThirdPartyCompany> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT t FROM ThirdPartyCompany t WHERE t.shortName = :shortName AND (:id IS NULL OR t.id != :id)")
    Optional<ThirdPartyCompany> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}

