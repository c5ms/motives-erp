package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.file.SysFile;

public interface ProductionContractGenerator {

    SysFile generateContract(ProductionOrder order) throws  Exception;
}
