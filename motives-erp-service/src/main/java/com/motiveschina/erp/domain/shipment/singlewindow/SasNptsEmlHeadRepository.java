package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SasNptsEmlHeadRepository extends DomainRepository<SasNptsEmlHead, Long> {
    SasNptsEmlHead findByEmlNo(String emlNo);

    List<SasNptsEmlHead> findByStatus(SasNptsEmlHeadStatus status);

    @Query("SELECT DISTINCT h FROM SasNptsEmlHead h LEFT JOIN FETCH h.sasNptsEmlImgs WHERE h.status = :status")
    List<SasNptsEmlHead> findByStatusWithImgs(SasNptsEmlHeadStatus status);

    @Query("SELECT h FROM SasNptsEmlHead h LEFT JOIN FETCH h.sasNptsEmlImgs WHERE h.emlNo = :emlNo")
    SasNptsEmlHead findByEmlNoWithImgs(String emlNo);
}
