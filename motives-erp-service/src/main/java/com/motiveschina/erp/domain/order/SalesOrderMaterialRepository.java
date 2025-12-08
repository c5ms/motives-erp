package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesOrderMaterialRepository extends DomainRepository<SalesOrderMaterial, Long> {

    @Query("SELECT som FROM SalesOrderMaterial som WHERE som.execution.customerId = :customerId AND som.execution.styleNo = :styleNo and som.isPurchasable=true ")
    List<SalesOrderMaterial> listPurchasableMaterials(@Param("customerId") Long customerId,
                                                      @Param("styleNo") String styleNo);

}

