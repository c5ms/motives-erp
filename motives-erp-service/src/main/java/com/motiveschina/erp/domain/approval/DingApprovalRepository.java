package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DingApprovalRepository extends DomainRepository<DingApproval, Long> {

    @Query("SELECT a FROM DingApproval a WHERE a.status = :status")
    List<DingApproval> findByStatus(@Param("status") DingApprovalStatus status);

    DingApproval findByProcessInstanceId(String processInstanceId);

    @Query(value = "SELECT * FROM ding_approval WHERE JSON_EXTRACT(basic_info, '$.id') = :id", nativeQuery = true)
    Optional<DingApproval> findByBasicInfoId(@Param("id") Long id);
}

