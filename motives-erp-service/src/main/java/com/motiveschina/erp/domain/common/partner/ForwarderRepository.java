package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ForwarderRepository extends DomainRepository<Forwarder, Long> {
    @Query("SELECT f FROM Forwarder f WHERE f.name = :name AND (:id IS NULL OR f.id != :id)")
    Optional<Forwarder> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT f FROM Forwarder f WHERE f.shortName = :shortName AND (:id IS NULL OR f.id != :id)")
    Optional<Forwarder> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}

