package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.domain.common.file.SysFile;

public interface PurchaseContractGenerator {

    SysFile generateContract(PurchaseContract contract) throws Exception;
}

