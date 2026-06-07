package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SasNptsEmlImgRepository extends DomainRepository<SasNptsEmlImg, Long> {

    @Query("SELECT img FROM SasNptsEmlImg img " +
           "JOIN img.sasNptsEmlHead head " +
           "WHERE head.status = :status " +
           "ORDER BY head.emlNo, img.gdsSeqNo")
    List<SasNptsEmlImg> findByHeadStatus(@Param("status") SasNptsEmlHeadStatus status);

    @Query("SELECT img FROM SasNptsEmlImg img " +
           "JOIN img.sasNptsEmlHead head " +
           "WHERE head.status = :status " +
           "AND (:searchText IS NULL OR " +
           "     head.emlNo LIKE CONCAT('%', :searchText, '%') OR " +
           "     img.gdsNm LIKE CONCAT('%', :searchText, '%') OR " +
           "     img.gdeCd LIKE CONCAT('%', :searchText, '%') OR " +
           "     img.endprdGdsSpcfModelDesc LIKE CONCAT('%', :searchText, '%')) " +
           "ORDER BY head.emlNo, img.gdsSeqNo")
    List<SasNptsEmlImg> searchByHeadStatusAndText(
        @Param("status") SasNptsEmlHeadStatus status,
        @Param("searchText") String searchText
    );
}
