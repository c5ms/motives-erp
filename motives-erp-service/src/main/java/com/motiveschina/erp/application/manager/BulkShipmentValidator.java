package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.framework.core.BusinessException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BulkShipmentValidator {

    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;

    public void validate(ProductionSchedule schedule) {
    }

    private void validateMaterialReady(ProductionSchedule schedule) {
        var requests = productionMaterialRequestRepository.findByScheduleId(schedule.getId());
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
        var items = receiptItemRepository.findByProductionScheduleId(schedule.getId());
        if (CollUtil.isEmpty(items)) {
            return;
        }
        var notSettledReceipts = new ArrayList<MaterialPurchaseReceipt>();
        for (var item : items) {
            if (item.getReceipt() != null) {
                var receipt = item.getReceipt();
                if (!BooleanUtil.isTrue(receipt.getIsSettled())) {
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
