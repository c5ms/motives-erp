package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShipmentValidator {

    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final MaterialBatchRepository materialBatchRepository;

    public void validate(ProductionSchedule schedule) {
    }

    private void validateMaterialReady(ProductionSchedule schedule) {
        var requests = productionMaterialRequestRepository.findByProductionSchedule_Id(schedule.getId());
        if (CollUtil.isEmpty(requests)) {
            return;
        }
        var notReadyRequests = requests.stream()
            .filter(r -> !BooleanUtil.isTrue(r.getIsReady()))
            .toList();
        if (CollUtil.isNotEmpty(notReadyRequests)) {
            var details = new ArrayList<String>();
            for (var r : notReadyRequests) {
                details.add(String.format("物料[%s]需求量%.2f，已入库%.2f",
                    r.getMaterial().getCode(),
                    r.getProductionDemandQty(),
                    r.getReceivedQty()));
            }
            throw BusinessException.of("产线物料尚未齐料：" + String.join("；", details));
        }
    }

    private void validateMaterialSettled(ProductionSchedule schedule) {
        var items = materialBatchRepository.findByProductionScheduleId(schedule.getId());
        if (CollUtil.isEmpty(items)) {
            return;
        }
        var notSettledReceipts = new ArrayList<MaterialReceipt>();
        for (var item : items) {
            if (item.getMaterialReceipt() != null) {
                var receipt = item.getMaterialReceipt();
                if (receipt.getSettlementProgress() != SettlementProgress.COMPLETED) {
                    notSettledReceipts.add(receipt);
                }
            }
        }
        if (CollUtil.isNotEmpty(notSettledReceipts)) {
            var details = new ArrayList<String>();
            for (var r : notSettledReceipts) {
                details.add(String.format("入库单[%s]", r.getNo()));
            }
            throw BusinessException.of("入库物料尚未结算：" + String.join("、", details));
        }
    }
}
