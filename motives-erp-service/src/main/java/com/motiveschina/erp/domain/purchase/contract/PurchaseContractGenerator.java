package com.motiveschina.erp.domain.purchase.contract;

import com.motiveschina.erp.domain.common.file.SysFile;

public interface PurchaseContractGenerator {

    SysFile generateContract(PurchaseContract contract) throws Exception;

}

