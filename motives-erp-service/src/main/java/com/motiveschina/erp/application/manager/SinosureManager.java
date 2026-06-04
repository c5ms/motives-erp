package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.sinosure.Sinosure;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 出口险管理器
 * 定位：跨模块协调层
 */
@Component
@RequiredArgsConstructor
public class SinosureManager {

    private final BulkShipmentRepository bulkShipmentRepository;

    /**
     * 筛选可关联的成衣走货计划
     */
    public List<BulkShipment> findAvailableBulkShipments(Sinosure sinosure) {
        var allShipments = bulkShipmentRepository.findAll();

        return allShipments.stream()
            .filter(shipment -> isNotLinkedToOtherSinosure(shipment, sinosure))
            .toList();
    }

    /**
     * 规则：成衣走货计划未被其他出口险单据关联（sinosure_id 为 null 或等于当前单据ID）
     */
    private boolean isNotLinkedToOtherSinosure(BulkShipment shipment, Sinosure currentSinosure) {
        var linkedSinosure = shipment.getSinosure();
        if (linkedSinosure == null) {
            return true;
        }

        if (currentSinosure == null) {
            return false;
        }

        return Objects.equals(linkedSinosure.getId(), currentSinosure.getId());
    }
}