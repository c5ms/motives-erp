package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.file.SysFile;

public interface MaterialPurchaseContractGenerator {

    SysFile generateContract(MaterialPurchaseContract contract) throws  Exception;
}
