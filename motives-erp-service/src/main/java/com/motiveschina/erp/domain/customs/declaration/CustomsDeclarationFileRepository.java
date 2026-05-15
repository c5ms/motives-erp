package com.motiveschina.erp.domain.customs.declaration;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomsDeclarationFileRepository extends DomainRepository<CustomsDeclarationFile, Long>, JpaRepository<CustomsDeclarationFile, Long> {
    List<CustomsDeclarationFile> findByCustomsDeclarationId(Long declarationId);
}