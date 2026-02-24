package com.motiveschina.erp.domain.sys.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialRepository extends DomainRepository<Material, Long> {

    @NotNull
    @EntityGraph(attributePaths = {Material.Fields.supplier, Material.Fields.customer, Material.Fields.materialType})
    Page<Material> findAll(@Nullable Specification<Material> spec, @NotNull Pageable pageable);
}

