package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseOrderDto;
import com.motiveschina.erp.application.model.query.PurchaseOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
import com.motiveschina.erp.domain.purchase.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final MaterialRequirementRepository materialRequirementRepository;
    private final CustomerRepository customerRepository;
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder save(PurchaseOrderDto dto) {
        var purchaseOrder = Optional.ofNullable(dto.getId())
            .map(purchaseOrderRepository::require)
            .orElseGet(PurchaseOrder::new);

        purchaseOrder.setMaterialCategory(dto.getMaterialCategory());
        purchaseOrder.setRemark(dto.getRemark());

        if (purchaseOrder.isNew()) {
            purchaseOrder.setType(dto.getType());
            purchaseOrder.setCustomer(customerRepository.require(dto.getCustomerId()));
            purchaseOrder.setStyleNo(dto.getStyleNo());
            purchaseOrder.setNo(ServiceUtils.nextNo(NoType.PURCHASE_ORDER));
            purchaseOrder.setStatus(com.motiveschina.erp.domain.purchase.PurchaseOrderStatus.DRAFT);
        }

        return purchaseOrderRepository.save(purchaseOrder);
    }

    @Transactional(readOnly = true)
    public Page<PurchaseOrder> query(PurchaseOrderQuery query, Pageable pageable) {
        var filter = PurchaseOrderFilter.builder()
            .orderNo(query.getOrderNo())
            .materialCategory(query.getMaterialCategory())
            .type(query.getType())
            .status(query.getStatus())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .build();
        return purchaseOrderRepository.query(filter, pageable);
    }


    public void addItems(Long id, List<Long> salesOrderMaterialIds) {
        var purchaseOrder = purchaseOrderRepository.require(id);
        var materials = salesOrderMaterialRepository.findAllById(salesOrderMaterialIds);

        materials.forEach(material -> {
            var requirements = materialRequirementRepository.findByOrderMaterialId(material.getId());
            for (MaterialRequirement requirement : requirements) {
                purchaseOrder.addNewItem(requirement);
            }
        });
        purchaseOrderRepository.save(purchaseOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var purchaseOrder = purchaseOrderRepository.require(id);
        AssertionUtils.must(purchaseOrder.getStatus() == com.motiveschina.erp.domain.purchase.PurchaseOrderStatus.DRAFT, PurchaseOrder.INVALID_STATUS);
        purchaseOrderRepository.delete(purchaseOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder submit(Long id) {
        var purchaseOrder = purchaseOrderRepository.require(id);
        purchaseOrder.submit();
        return purchaseOrderRepository.save(purchaseOrder);
    }


}
