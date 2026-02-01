package com.motiveschina.erp.domain.material.prepare;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialPrepOrderRepository extends DomainRepository<MaterialPrepOrder, Long> {

    @Query("select m from MaterialPrepOrder m where m.no = :no")
    Optional<MaterialPrepOrder> findByNo(@Param("no") No no);
}


