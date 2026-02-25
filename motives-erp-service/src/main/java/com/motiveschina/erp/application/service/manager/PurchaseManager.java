package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.material.purchase.*;
import com.motiveschina.erp.domain.material.receive.*;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseManager {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractGenerator materialPurchaseContractGenerator;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;


    public void generateContractFileIfPossible(MaterialPurchaseContract contract) {
        try {
            if (contract.isCompleted()) {
                var sysFile = materialPurchaseContractGenerator.generateContract(contract);
                contract.setContractFile(sysFile);
            }
            materialPurchaseContractRepository.save(contract);
        } catch (Exception e) {
            throw BusinessException.of("合同生成失败");
        }
    }

    public void submitContract(MaterialPurchaseContract contract) {
        contract.submit();
        materialPurchaseContractRepository.save(contract);

        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        for (MaterialPurchaseSchedule purchaseSchedule : purchaseSchedules) {
            signupContract(purchaseSchedule);
            purchaseSchedule.tidy();
            materialPurchaseScheduleRepository.save(purchaseSchedule);
        }
    }

    public void revokeContract(MaterialPurchaseContract contract) {
        contract.revoke();
        materialPurchaseContractRepository.save(contract);

        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        for (MaterialPurchaseSchedule purchaseSchedule : purchaseSchedules) {
            signupContract(purchaseSchedule);
            purchaseSchedule.tidy();
            materialPurchaseScheduleRepository.save(purchaseSchedule);
        }
    }

    private void signupContract(MaterialPurchaseSchedule purchaseSchedule) {
        var request = purchaseSchedule.getRequest();
        var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
        request.updateQuantity(allPurchaseSchedules);
        materialRequestRepository.save(request);
    }

    public void saveContract(MaterialPurchaseContract contract) {
        // 重新刷新合同内容
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        contract.signup(purchaseSchedules);

        generateContractFileIfPossible(contract);
        materialPurchaseContractRepository.save(contract);
    }

    public void deleteContract(MaterialPurchaseContract contract) {
        // 取消采购计划与合同的关系
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        purchaseSchedules.forEach(MaterialPurchaseSchedule::clearContract);
        materialPurchaseScheduleRepository.saveAll(purchaseSchedules);

        materialPurchaseContractRepository.delete(contract);
    }

    public void removeSchedule(MaterialPurchaseContract contract, MaterialPurchaseSchedule purchaseSchedule) {
        purchaseSchedule.clearContract();
        materialPurchaseScheduleRepository.save(purchaseSchedule);

        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        contract.signup(purchaseSchedules);
        materialPurchaseContractRepository.save(contract);
    }

    public void removeFee(MaterialPurchaseContract contract, MaterialPurchaseSchedule purchaseSchedule, Long feeId) {
        purchaseSchedule.removeFee(feeId);
        purchaseSchedule.tidy();
        materialPurchaseScheduleRepository.save(purchaseSchedule);

        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        contract.signup(purchaseSchedules);
        materialPurchaseContractRepository.save(contract);
    }

    public void materialPurchaseReceive(MaterialPurchaseReceipt receipt) {
        for (MaterialPurchaseReceiptItem item : receipt.getItems()) {
            tidyMaterialPurchase(item.getPurchaseId());
        }

        var contract = materialPurchaseContractRepository.require(receipt.getContractId());

        // 重新刷新合同内容
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        contract.signup(purchaseSchedules);
    }

    public void materialPurchaseReturn(MaterialPurchaseReturn materialPurchaseReturn) {
        if (materialPurchaseReturn == null || materialPurchaseReturn.getItems() == null) {
            return;
        }
        var purchaseIds = materialPurchaseReturn.getItems().stream()
            .map(MaterialPurchaseReturnItem::getPurchaseId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        for (Long purchaseId : purchaseIds) {
            tidyMaterialPurchase(purchaseId);
        }

        var contract = materialPurchaseContractRepository.require(materialPurchaseReturn.getContractId());

        // 重新刷新合同内容
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        contract.signup(purchaseSchedules);
    }

    private void tidyMaterialPurchase(Long purchaseId) {
        var purchaseSchedule = materialPurchaseScheduleRepository.require(purchaseId);
        var totalReceivedQty = materialPurchaseReceiptRepository.sumReceivedQty(purchaseSchedule.getId(), MaterialPurchaseReceiptStatus.EFFECTIVE);
        var totalReturnedQty = materialPurchaseReturnRepository.sumReturnedQty(purchaseSchedule.getId(), MaterialPurchaseReturnStatus.EFFECTIVE);
        purchaseSchedule.setReturnedQty(totalReturnedQty);
        purchaseSchedule.setReceivedQty(totalReceivedQty);
        var hasFinalReceipt = materialPurchaseReceiptRepository.existsByPurchaseIdAndStatusAndIsFinal(purchaseSchedule.getId(), MaterialPurchaseReceiptStatus.EFFECTIVE);
        purchaseSchedule.setIsReceived(hasFinalReceipt);
        materialPurchaseScheduleRepository.save(purchaseSchedule);
    }
}
