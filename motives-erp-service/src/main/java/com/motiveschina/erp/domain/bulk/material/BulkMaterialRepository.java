package com.motiveschina.erp.domain.bulk.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkMaterialRepository extends DomainRepository<BulkMaterial, Long> {

    @Query("select m from BulkMaterial m where m.bom.id = ?1")
    List<BulkMaterial> findByBomId(Long bomId);

}

