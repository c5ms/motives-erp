package com.motiveschina.erp.domain.common.dictionary;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BizDictRepository extends DomainRepository<BizDict, Long> {

    List<BizDict> findByDictionary(String dictionary);
}

