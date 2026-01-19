package com.motiveschina.erp.domain.bulk.material;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialPreparationRepository extends DomainRepository<MaterialPreparation, Long> {

    @Query("select m from MaterialPreparation m where m.no = :no")
    Optional<MaterialPreparation> findByNo(@Param("no") No no);
}


