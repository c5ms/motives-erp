package com.motiveschina.erp.domain.declaration.element;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DeclarationElementTemplateRepository extends DomainRepository<DeclarationElementTemplate, Long> {

    Optional<DeclarationElementTemplate> findFirstByStyle_IdOrderByCreateAtDesc(Long styleId);

    Optional<DeclarationElementTemplate> findFirstByMaterial_IdOrderByCreateAtDesc(Long materialId);

    @Query("SELECT t FROM DeclarationElementTemplate t WHERE " +
           "(:type IS NULL OR t.type = :type) AND " +
           "(:keyword IS NULL OR t.style.styleNo LIKE %:keyword% OR t.material.code LIKE %:keyword%)")
    Page<DeclarationElementTemplate> query(@Param("type") DeclarationElementType type,
                                           @Param("keyword") String keyword,
                                           Pageable pageable);
}
