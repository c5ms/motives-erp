package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BulkBomRepository extends DomainRepository<BulkBom, Long> {

    @EntityGraph(attributePaths = {BulkBom.Fields.images})
    @Query("SELECT b FROM BulkBom b WHERE b.id = :id")
    Optional<BulkBom> findByIdWithImages(@Param("id") Long id);
}
