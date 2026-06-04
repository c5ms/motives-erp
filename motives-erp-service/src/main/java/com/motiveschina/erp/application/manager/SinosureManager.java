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
     * 规则：客户已勾选投保状态
     */
    public List<BulkShipment> findAvailableBulkShipments(Sinosure sinosure) {
        var allShipments = bulkShipmentRepository.findAll();

        return allShipments.stream()
            .filter(shipment -> isNotLinkedToOtherSinosure(shipment, sinosure))
            .filter(shipment -> isCustomerInsured(shipment))
            .toList();
    }

    /**
     * 规则：客户已勾选投保状态（isInsured = true）
     */
    private boolean isCustomerInsured(BulkShipment shipment) {
        var customer = shipment.getCustomer();
        if (customer == null) {
            return false;
        }
        return Boolean.TRUE.equals(customer.getIsInsured());
    }

    /**
     * 规则：成衣走货计划未被任何出口险单据关联（sinosure_id 必须为 null）
     */
    private boolean isNotLinkedToOtherSinosure(BulkShipment shipment, Sinosure currentSinosure) {
        return shipment.getSinosure() == null;
    }
}