package com.motiveschina.erp.domain.production.contract;

import com.motiveschina.erp.domain.sys.file.SysFile;

public interface ProductionContractGenerator {

    SysFile generateContract(ProductionContract contract) throws Exception;
}
