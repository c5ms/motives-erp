package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialDevRequestRepository extends DomainRepository<MaterialDevRequest, Long> {

    @Query("select r from MaterialDevRequest r where r.apply.id = :applyId")
    Optional<MaterialDevRequest> findByApplyId(@Param("applyId") Long applyId);
}
