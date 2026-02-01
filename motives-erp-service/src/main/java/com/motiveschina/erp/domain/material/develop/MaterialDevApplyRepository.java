package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialDevApplyRepository extends DomainRepository<MaterialDevApply, Long> {

    @Query("select m from MaterialDevApply m where m.no = :no")
    Optional<MaterialDevApply> findByNo(@Param("no") No no);
}
