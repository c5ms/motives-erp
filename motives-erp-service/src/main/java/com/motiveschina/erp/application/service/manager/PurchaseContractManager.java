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
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseContractManager {

    private final PurchaseContractRepository purchaseContractRepository;
    private final FileManager fileManager;
    private final PurchaseContractGenerator purchaseContractGenerator;
    private final MaterialScheduleRepository materialScheduleRepository;

    public PurchaseContract submit(Long id)throws Exception {
        var contract = purchaseContractRepository.require(id);
        contract.submit();
        generateContractFileIfPossible(contract);
        purchaseContractRepository.save(contract);
        adjustContractForSchedules(contract);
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

    public void applySchedule(MaterialSchedule schedule, PurchaseContract contract) {
        schedule.signupContract(contract.getId());
        var scheduleStatus = switch (contract.getStatus()) {
            case DRAFT, REVOKED, REVIEW, REFUSE -> MaterialScheduleStatus.CONTRACT_DRAFT;
            case EFFECTIVE -> MaterialScheduleStatus.CONTRACT_EFFECTIVE;
        };
        schedule.setStatus(scheduleStatus);
        materialScheduleRepository.save(schedule);
    }

    public void adjustContractForSchedules(PurchaseContract contract) {
        // 撤销关联的所有计划，避免合同中已经删除掉某些采购计划
        var schedules = materialScheduleRepository.findByContractId(contract.getId());
        schedules.forEach(MaterialSchedule::releaseContract);

        // 合同中所有剩下的计划签订到此合同中
        for (var item : CollectionUtils.emptyIfNull(contract.getItems())) {
            var scheduleId = item.getScheduleId();
            var schedule = materialScheduleRepository.require(scheduleId);
            applySchedule(schedule, contract);
        }
    }

}
