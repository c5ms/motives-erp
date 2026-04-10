package com.motiveschina.erp.domain.bulk.vas;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VasBomItemRepository extends DomainRepository<VasBomItem, Long> {

    @Query("select i from VasBomItem i where i.vasBom.id = ?1")
    List<VasBomItem> findByVasBomId(Long vasBomId);

    @Query("select i from VasBomItem i where i.vasBom.id = ?1 and i.skuCode = ?2 and i.material.id = ?3")
    VasBomItem findByVasBomIdAndSkuCodeAndMaterialId(Long vasBomId, String skuCode, Long materialId);
}