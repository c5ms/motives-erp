package com.motiveschina.erp.domain.sys.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRepository extends DomainRepository<Material, Long> {

    @NotNull
    @EntityGraph(attributePaths = {Material.Fields.supplier, Material.Fields.customer, Material.Fields.type})
    Page<Material> findAll(@Nullable Specification<Material> spec, @NotNull Pageable pageable);

    @Query("SELECT m FROM Material m WHERE m.materialDevOrder.id = :devOrderId")
    List<Material> findByMaterialDevOrderId(@Param("devOrderId") Long devOrderId);

    @Query("SELECT m FROM Material m WHERE m.materialDevOrder IS NULL")
    List<Material> findUnboundMaterials();
}

