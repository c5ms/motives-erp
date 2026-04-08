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

    @Query("SELECT t FROM DeclarationElementTemplate t LEFT JOIN t.style s LEFT JOIN t.material m WHERE " +
           "(:type IS NULL OR t.type = :type) AND " +
           "(:keyword IS NULL OR s.styleName LIKE CONCAT('%', :keyword, '%') OR m.invoiceName LIKE CONCAT('%', :keyword, '%'))")
    Page<DeclarationElementTemplate> query(@Param("type") DeclarationElementType type,
                                           @Param("keyword") String keyword,
                                           Pageable pageable);

    @Query("SELECT t FROM DeclarationElementTemplate t WHERE " +
           "t.type = :type AND " +
           "(:styleId IS NULL OR t.style.id = :styleId) AND " +
           "(:materialId IS NULL OR t.material.id = :materialId) AND " +
           "(:hsCode IS NULL OR t.hsCode = :hsCode) AND " +
           "(:declarationName IS NULL OR t.declarationName = :declarationName) AND " +
           "(:declarationElement IS NULL OR t.declarationElement = :declarationElement) AND " +
           "(:unit IS NULL OR t.unit = :unit) AND " +
           "(:domesticSource IS NULL OR t.domesticSource = :domesticSource)")
    Optional<DeclarationElementTemplate> findExactMatch(@Param("type") DeclarationElementType type,
                                                        @Param("styleId") Long styleId,
                                                        @Param("materialId") Long materialId,
                                                        @Param("hsCode") String hsCode,
                                                        @Param("declarationName") String declarationName,
                                                        @Param("declarationElement") String declarationElement,
                                                        @Param("unit") String unit,
                                                        @Param("domesticSource") String domesticSource);
}
