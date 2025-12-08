package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.purchase.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseTaskGenerator {

    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final PurchaseTaskRepository purchaseTaskRepository;
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;
    private final MaterialRequirementRepository materialRequirementRepository;

    public void createFor(SalesOrderMaterial soMaterial) {
        if (!soMaterial.isPurchasable()) {
            return;
        }
        var material = materialRepository.require(soMaterial.getMaterialId());
        var customer = customerRepository.require(soMaterial.getExecution().getCustomerId());
        var orders = salesOrderRepository.findByExecutionId(soMaterial.getExecution().getId());
        var purchaseTask = purchaseTaskRepository.findBySalesOrderMaterialId(soMaterial.getId())
            .orElseGet(() -> PurchaseTask.of(material).forSalesOrder(customer, soMaterial.getId()));
        var requirements = getMaterialRequirements(soMaterial, orders);

        purchaseTask.setRequirements(requirements);
        purchaseTask.tidyQty();
        purchaseTaskRepository.save(purchaseTask);

        soMaterial.setDemandQty(purchaseTask.getQuantity().getDemandQty());
        soMaterial.setAcquiredQty(purchaseTask.getQuantity().getAcquiredQty());
        soMaterial.tidyState();
        salesOrderMaterialRepository.save(soMaterial);
    }

    private ArrayList<MaterialRequirement> getMaterialRequirements(SalesOrderMaterial soMaterial, List<SalesOrder> orders) {
        var requirements = new ArrayList<MaterialRequirement>();
        for (SalesOrder order : orders) {
            if (!order.isPurchasable()) {
                continue;
            }
            //todo  物料采购已被满足 如果全部删除了重新规划物料清单 逻辑可能有问题？  但是简单暴力，。
            var newRequirements = order.getItems()
                .stream()
                .map(item -> createRequirement(soMaterial, item))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

            requirements.addAll(newRequirements);
        }
        return requirements;
    }


    public void revokeFor(SalesOrderMaterial material) {
        var requirements = materialRequirementRepository.findByOrderMaterialId(material.getId());

        for (MaterialRequirement requirement : requirements) {
//            if (!requirement.isPurchased()) {
//                materialRequirementRepository.delete(requirement);
//            } else {
//                requirement.cancel();
//                materialRequirementRepository.save(requirement);
//            }
            requirement.cancel();
        }
    }


    private Optional<MaterialRequirement> createRequirement(SalesOrderMaterial soMaterial, SalesOrderItem item) {
        var order = item.getSalesOrder();
        var material = materialRepository.require(soMaterial.getMaterialId());
        var demandQty = soMaterial.calculateDemandQty(item);
        if (BigDecimal.ZERO.equals(demandQty)) {
            return Optional.empty();
        }

        // todo 提取物料需求的构造方法
        var requirement = new MaterialRequirement();
        requirement.setOrderId(order.getId());
        requirement.setOrderItemId(item.getId());
        requirement.setOrderMaterialId(soMaterial.getId());
        requirement.setOrderNo(order.getNo());
        requirement.setCustomerOrderNo(order.getCustomerOrderNo());
        requirement.setCustomerOrderItemNo(order.getCustomerOrderItemNo());
        requirement.setStyleNo(order.getStyleNo());
        requirement.setMaterial(material);
        requirement.setMaterialCategory(soMaterial.getCategory());
        requirement.setCustomer(order.getCustomer());
        requirement.setColor(soMaterial.getMaterialColorBy(item).orElse(null));
        requirement.setSize(soMaterial.getMaterialSizeBy(item).orElse(null));
        requirement.setExecutionId(soMaterial.getExecution().getId());
        requirement.setAcquiredQty(BigDecimal.ZERO);
        requirement.setDemandQty(demandQty);
        requirement.setPurchasableQty(demandQty);

        if (soMaterial.isSelfPurchase()) {
            requirement.setStatus(MaterialRequirementStatus.PENDING);
        } else {
            requirement.setStatus(MaterialRequirementStatus.EXEMPT);
        }

        return Optional.of(requirement);


    }


}
