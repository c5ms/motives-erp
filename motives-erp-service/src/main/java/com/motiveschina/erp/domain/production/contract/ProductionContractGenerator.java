package com.motiveschina.erp.domain.production.contract;

import com.motiveschina.erp.domain.common.file.SysFile;

public interface ProductionContractGenerator {

    SysFile generateContract(ProductionContract contract) throws  Exception;
}
