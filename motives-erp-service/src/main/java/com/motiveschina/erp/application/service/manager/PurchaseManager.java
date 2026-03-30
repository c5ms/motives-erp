package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.material.purchase.*;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseManager {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractGenerator materialPurchaseContractGenerator;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseContractEntryRepository materialPurchaseContractEntryRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;

    public void generateContractFileIfPossible(MaterialPurchaseContract contract) {
        try {
            if (contract.isCompleted()) {
                var sysFile = materialPurchaseContractGenerator.generateContract(contract);
                contract.setContractFile(sysFile);
            }
            materialPurchaseContractRepository.save(contract);
        } catch (Exception e) {
            log.error("合同生成失败", e);
            throw BusinessException.of("合同生成失败",e.getMessage());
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

    public void refreshContractReceiptTotals(MaterialPurchaseContract contract) {
        var entries = materialPurchaseContractEntryRepository.findByContractId(contract.getId());
        var statuses = List.of(MaterialPurchaseReceiptStatus.DRAFT, MaterialPurchaseReceiptStatus.CANCELED, MaterialPurchaseReceiptStatus.EFFECTIVE);
        var items = materialPurchaseReceiptItemRepository.findByContractIdAndReceiptStatusIn(contract.getId(), statuses);

        for (var entry : entries) {
            var entryItems = items.stream()
                .filter(item -> item.getContractEntry().hasTheSameId(entry))
                .toList();
            entry.update(entryItems);
        }
        materialPurchaseContractEntryRepository.saveAll(entries);
    }
}
