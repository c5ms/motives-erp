package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractGenerator;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseManager {

    private final FileManager fileManager;
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractGenerator materialPurchaseContractGenerator;
    private final MaterialPurchaseRepository materialPurchaseRepository;

    public void submitContract(MaterialPurchaseContract contract) {
        // 合同提交生效
        contract.submit();
        materialPurchaseContractRepository.save(contract);

        // 更新物料采购计划的状态
        var purchases = materialPurchaseRepository.findByContractId(contract.getId());
        purchases.forEach(schedule -> signupContract(schedule, contract));
    }

    public void generateContractFileIfPossible(MaterialPurchaseContract contract) throws Exception {
        if (contract.isCompleted()) {
            if (contract.getContractFile() != null) {
                fileManager.removeFile(contract.getContractFile());
            }
            var sysFile = materialPurchaseContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }

    public void revokeContract(MaterialPurchaseContract contract) {
        contract.revoke();
        materialPurchaseContractRepository.save(contract);

        var purchases = materialPurchaseRepository.findByContractId(contract.getId());
        purchases.forEach(purchase -> signupContract(purchase, contract));
    }

    public void signupContract(MaterialPurchase purchase, MaterialPurchaseContract contract) {
        var scheduleStatus = switch (contract.getStatus()) {
            case DRAFT, REVOKED, REVIEW, REFUSE -> MaterialPurchaseStatus.CONTRACT_DRAFT;
            case EFFECTIVE -> MaterialPurchaseStatus.CONTRACT_EFFECTIVE;
        };
        purchase.signupContract(contract.getId());
        purchase.setStatus(scheduleStatus);
        materialPurchaseRepository.save(purchase);

        var request = purchase.getRequest();

        var allPurchases = materialPurchaseRepository.findByRequestId(request.getId());
        request.updateQuantity(allPurchases);
        materialRequestRepository.save(request);
    }


}
