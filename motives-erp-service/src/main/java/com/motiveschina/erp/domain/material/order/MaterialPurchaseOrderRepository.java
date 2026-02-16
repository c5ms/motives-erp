package com.motiveschina.erp.domain.material.order;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialPurchaseOrderRepository extends DomainRepository<MaterialPurchaseOrder, Long> {

    @Query("select m from MaterialPurchaseOrder m where m.no = :no")
    Optional<MaterialPurchaseOrder> findByNo(@Param("no") OrderNo no);
}
