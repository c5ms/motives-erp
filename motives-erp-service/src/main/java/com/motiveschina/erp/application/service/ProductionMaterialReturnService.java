package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.CreateProductionMaterialReturnCommand;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnItemDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReturnQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.production.material.*;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.model.IsCompleted;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductionMaterialReturnService {

    private final ProductionMaterialReturnRepository productionMaterialReturnRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionManager productionManager;
    private final InventoryRepository inventoryRepository;
    private final InventoryManager inventoryManager;

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturn create(CreateProductionMaterialReturnCommand command) {
        var schedule = productionScheduleRepository.require(command.getProductionScheduleId());
        AssertionUtils.must(schedule.getStockStatus() == IsCompleted.PENDING, "该排产已和料，不可再次发起");

        var bulkOrderId = schedule.getBulkOrderId();
        var factory = schedule.getFactory();

        var returnDoc = new ProductionMaterialReturn();
        returnDoc.setNo(ServiceUtils.nextNo(NoType.FACTORY_MATERIAL_RETURN));
        returnDoc.setFactory(schedule.getFactory());
        returnDoc.setCustomer(schedule.getCustomer());
        returnDoc.setBulkOrderId(bulkOrderId);
        returnDoc.setProductionScheduleId(schedule.getId());

        var inventories = inventoryRepository.findBulkMaterial(bulkOrderId, factory.getId(), InventoryStatus.NORMAL);

        AssertionUtils.mustNot(inventories.isEmpty(), "该排产未登记任何收料，无法做和料");

        for (Inventory inventory : inventories) {
            var item = new ProductionMaterialReturnItem();
            item.setMaterial(inventory.getUnit().getMaterial());
            item.setInventoryId(inventory.getId());
            item.setReceivedQty(inventory.getQuantity().getTotalQty());
            item.setExpectedConsumeQty(BigDecimal.ZERO);
            returnDoc.addItem(item);
            // todo 根据物料合并核料项目
        }


        productionMaterialReturnRepository.save(returnDoc);

        schedule.withStockStatus(IsCompleted.ONGOING);
        productionScheduleRepository.save(schedule);

        return returnDoc;
    }

    @Transactional(readOnly = true)
    public Page<ProductionMaterialReturn> query(ProductionMaterialReturnQuery query, Pageable pageable) {
        var filter = ProductionMaterialReturnFilter.builder()
            .productionScheduleId(query.getProductionScheduleId())
            .factoryId(query.getFactoryId())
            .customerId(query.getCustomerId())
            .status(query.getStatus())
            .build();
        return productionMaterialReturnRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        productionMaterialReturnRepository.delete(returnDoc);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.withStockStatus(IsCompleted.PENDING);
        productionScheduleRepository.save(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturn updateItems(Long id, List<ProductionMaterialReturnItemDto> itemDtos) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING || returnDoc.getStatus() == ProductionMaterialReturnStatus.CANCELED, "只有待完成或已撤销状态的核料单可修改明细");
        if (CollectionUtils.isEmpty(itemDtos)) {
            return returnDoc;
        }
        for (ProductionMaterialReturnItemDto dto : itemDtos) {
            if (dto.getId() == null) {
                continue;
            }
            returnDoc.getItems().stream()
                .filter(item -> Objects.equals(item.getId(), dto.getId()))
                .findFirst()
                .ifPresent(item -> {
                    if (dto.getActualRemainQty() != null) {
                        item.setActualRemainQty(dto.getActualRemainQty());
                    }
                    if (dto.getBusinessRemark() != null) {
                        item.setBusinessRemark(dto.getBusinessRemark());
                    }
                    if (dto.getFactoryRemark() != null) {
                        item.setFactoryRemark(dto.getFactoryRemark());
                    }
                    item.tidy();
                });
        }
        return productionMaterialReturnRepository.save(returnDoc);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturn submit(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING || returnDoc.getStatus() == ProductionMaterialReturnStatus.CANCELED, "只有待完成或已撤销状态的核料单可提交");
        returnDoc.setStatus(ProductionMaterialReturnStatus.COMPLETED);
        productionMaterialReturnRepository.save(returnDoc);

        inventoryManager.confirmProductionMaterialReturn(returnDoc);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.withStockStatus(IsCompleted.COMPLETED);
        productionScheduleRepository.save(schedule);

        return returnDoc;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturn revoke(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        returnDoc.setStatus(ProductionMaterialReturnStatus.CANCELED);
        productionMaterialReturnRepository.save(returnDoc);

        inventoryManager.cancelProductionMaterialReturn(returnDoc);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.withStockStatus(IsCompleted.ONGOING);
        productionScheduleRepository.save(schedule);

        return returnDoc;
    }
}
