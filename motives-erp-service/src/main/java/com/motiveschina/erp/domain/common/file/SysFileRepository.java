package com.motiveschina.erp.domain.common.file;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SysFileRepository extends DomainRepository<SysFile, Long>, JpaSpecificationExecutor<SysFile> {
}
