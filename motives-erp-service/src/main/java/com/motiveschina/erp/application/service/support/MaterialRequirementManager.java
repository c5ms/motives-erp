package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.purchase.MaterialRequirement;
import com.motiveschina.erp.domain.purchase.MaterialRequirementRepository;
import com.motiveschina.erp.domain.purchase.MaterialRequirementStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialRequirementManager {

    private final MaterialRepository materialRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;
    private final MaterialRequirementRepository materialRequirementRepository;

    public void createFor(SalesOrderMaterial material) {
        if (!material.isEffective()) {
            return;
        }
        var orders = salesOrderRepository.findByExecutionId(material.getExecution().getId());
        for (SalesOrder order : orders) {
            if (!order.isEffective()) {
                continue;
            }
            //todo  物料采购已被满足 如果全部删除了重新规划物料清单 逻辑可能有问题？  但是简单暴力，。
            var existRequirements = materialRequirementRepository.findByOrderMaterialIdAndOrderId(material.getId(), order.getId());
            var newRequirements = createRequirements(material, order);

            // todo 考虑旧的需求可能已经被满足的情况。
            materialRequirementRepository.deleteAll(existRequirements);
            materialRequirementRepository.saveAll(newRequirements);
        }

        // 读取该物料的所有需求，统计满足情况
        // todo 优化统计满足情况的逻辑，减少数据加载量
        tidyStateFor(material);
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


    private List<MaterialRequirement> createRequirements(SalesOrderMaterial material, SalesOrder order) {
        return order.getItems()
            .stream()
            .map(item -> createRequirement(material, item))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
    }

    private void tidyStateFor(SalesOrderMaterial material) {
        // 更新需求变化
        var requirements = materialRequirementRepository.findByOrderMaterialId(material.getId());
        var demandQty = BigDecimal.valueOf(0);
        var acquiredQty = BigDecimal.valueOf(0);
        for (MaterialRequirement requirement : requirements) {
            demandQty = demandQty.add(requirement.getDemandQty());
            acquiredQty = acquiredQty.add(requirement.getAcquiredQty());
        }
        material.setDemandQty(demandQty);
        material.setAcquiredQty(acquiredQty);
        salesOrderMaterialRepository.save(material);
    }


    private Optional<MaterialRequirement> createRequirement(SalesOrderMaterial soMaterial, SalesOrderItem item) {
        var order = item.getSalesOrder();
        var material = materialRepository.require(soMaterial.getMaterialId());
        var demandQtyOpt = soMaterial.calculateDemandQty(item);

        return demandQtyOpt.map(demandQty -> {
            // todo 提取物料需求的构造方法

            var requirement = new MaterialRequirement();
            requirement.setOrderId(order.getId());
            requirement.setOrderItemId(item.getId());
            requirement.setOrderMaterialId(soMaterial.getId());
            requirement.setNo(order.getNo());
            requirement.setCustomerOrderNo(order.getCustomerOrderNo());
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
                requirement.setStatus(MaterialRequirementStatus.NOT_NEEDED);
            }

            return requirement;
        });


    }


}
