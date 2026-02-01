package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseContractEntryRepository extends DomainRepository<MaterialPurchaseContractEntry, Long> {


}

