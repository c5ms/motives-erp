package com.motiveschina.erp.domain.sys.company;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyRepository extends DomainRepository<Company, Long> {

    @Query("SELECT c FROM Company c WHERE c.status = :status")
    List<Company> findAllByStatus(@Param("status") CompanyStatus status);
}

