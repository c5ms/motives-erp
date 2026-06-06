package com.motiveschina.erp.domain.sys.file;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface SysFileRepository extends DomainRepository<SysFile, Long> {
    
    List<SysFile> findByCategoryAndBizId(String category, Long bizId);
    
    void deleteByCategoryAndBizId(String category, Long bizId);
}
