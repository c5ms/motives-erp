package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.approval.*;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleStatus;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import com.motiveschina.erp.domain.purchase.PurchaseContractGenerator;
import com.motiveschina.erp.domain.purchase.PurchaseContractRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseContractManager {

    private final PurchaseContractRepository purchaseContractRepository;
    private final FileManager fileManager;
    private final PurchaseContractGenerator purchaseContractGenerator;

    public PurchaseContract submit(Long id)throws Exception {
        var contract = purchaseContractRepository.require(id);
        contract.submit();
        generateContractFileIfPossible(contract);
        purchaseContractRepository.save(contract);
        return contract;
    }
    public void generateContractFileIfPossible(PurchaseContract contract) throws Exception {
        if (contract.canGenerate()) {
            if (contract.getContractFile() != null) {
                fileManager.removeFile(contract.getContractFile());
            }
            var sysFile = purchaseContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }


}
