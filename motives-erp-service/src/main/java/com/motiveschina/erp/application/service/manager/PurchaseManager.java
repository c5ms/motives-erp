package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractGenerator;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseManager {

    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final FileManager fileManager;
    private final MaterialPurchaseContractGenerator materialPurchaseContractGenerator;

    public MaterialPurchaseContract submitContract(Long id)throws Exception {
        var contract = materialPurchaseContractRepository.require(id);
        contract.submit();
        materialPurchaseContractRepository.save(contract);
        return contract;
    }
    public void generateContractFileIfPossible(MaterialPurchaseContract contract) throws Exception {
        if (contract.canGenerate()) {
            if (contract.getContractFile() != null) {
                fileManager.removeFile(contract.getContractFile());
            }
            var sysFile = materialPurchaseContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }


}
