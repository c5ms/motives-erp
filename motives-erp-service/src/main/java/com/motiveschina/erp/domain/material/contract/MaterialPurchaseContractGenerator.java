package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.common.file.SysFile;

public interface MaterialPurchaseContractGenerator {

    SysFile generateContract(MaterialPurchaseContract contract) throws Exception;

}

