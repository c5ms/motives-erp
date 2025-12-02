package com.motiveschina.erp.domain.purchase;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRequirementRepository extends JpaRepository<MaterialRequirement, Long> {

    List<MaterialRequirement> findByOrderMaterialId(@Param("orderMaterialId") Long orderMaterialId);

    List<MaterialRequirement> findByOrderMaterialIdAndOrderId(@Param("orderMaterialId") Long orderMaterialId, @Param("orderId") Long orderId);

    @Query("SELECT mr FROM MaterialRequirement mr WHERE mr.executionId = :executionId")
    List<MaterialRequirement> findByExecutionId(@Param("executionId") Long executionId);
}

