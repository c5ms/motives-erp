package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRequirementRepository extends DomainRepository<MaterialRequirement, Long> {

    List<MaterialRequirement> findByOrderMaterialId(@Param("orderMaterialId") Long orderMaterialId);

    @Query("SELECT mr FROM MaterialRequirement mr WHERE mr.executionId = :executionId")
    List<MaterialRequirement> findByExecutionId(@Param("executionId") Long executionId);

}

