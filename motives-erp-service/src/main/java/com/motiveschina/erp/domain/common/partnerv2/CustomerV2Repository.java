package com.motiveschina.erp.domain.common.partnerv2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerV2Repository extends DomainRepository<CustomerV2, Long> {
    @Query("SELECT c FROM CustomerV2 c WHERE c.name = :name AND (:id IS NULL OR c.id != :id)")
    Optional<CustomerV2> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT c FROM CustomerV2 c WHERE c.shortName = :shortName AND (:id IS NULL OR c.id != :id)")
    Optional<CustomerV2> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);

    @Query("SELECT c FROM CustomerV2 c WHERE c.code = :code AND (:id IS NULL OR c.id != :id)")
    Optional<CustomerV2> findByIdNotEqualAndCode(@Param("id") Long id, @Param("code") String code);
}
