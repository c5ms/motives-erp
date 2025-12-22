package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseHistoryRepository extends DomainRepository<MaterialPurchaseHistory, Long> {
    @Modifying
    @Query("DELETE FROM MaterialPurchaseHistory h WHERE h.supplierMaterial.id = :supplierMaterialId AND h.contractNo = :contractNo")
    void deleteBySupplierMaterialIdAndContractNo(@Param("supplierMaterialId") Long supplierMaterialId, @Param("contractNo") No contractNo);

    List<MaterialPurchaseHistory> findBySupplierMaterialIdOrderByPurchaseDateDesc(Long supplierMaterialId);

    List<MaterialPurchaseHistory> findTop1BySupplierMaterialIdOrderByPurchaseDateDesc(Long supplierMaterialId);
}
