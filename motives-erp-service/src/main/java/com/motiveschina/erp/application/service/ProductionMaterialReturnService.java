package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ProductionMaterialReturnConverter;
import com.motiveschina.erp.application.model.command.CreateProductionMaterialReturnCommand;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnItemDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReturnQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnItem;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.framework.core.Specifications;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionMaterialReturnService {

    private final ProductionMaterialReturnRepository productionMaterialReturnRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryManager inventoryManager;
    private final ProductionMaterialReturnConverter productionMaterialReturnConverter;

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto create(CreateProductionMaterialReturnCommand command) {
        var schedule = productionScheduleRepository.require(command.getProductionScheduleId());
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "该排产已核料，不可再次发起");

        var bulkOrder = schedule.getBulkOrder();
        AssertionUtils.must(bulkOrder != null, "排产未关联大货订单");
        
        var factory = schedule.getFactory();

        var returnDoc = new ProductionMaterialReturn();
        returnDoc.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_FACTORY_MATERIAL_RETURN));
        returnDoc.setFactory(schedule.getFactory());
        returnDoc.setCustomer(schedule.getCustomer());
        returnDoc.setBulkOrderId(bulkOrder.getId());
        returnDoc.setProductionScheduleId(schedule.getId());

        var inventories = inventoryRepository.findBulkMaterial(bulkOrder.getId(), factory.getId(), InventoryStatus.NORMAL);

        AssertionUtils.mustNot(inventories.isEmpty(), "该排产未登记任何收料，无法做核料");

        for (Inventory inventory : inventories) {
            var item = new ProductionMaterialReturnItem();
            item.setMaterial(inventory.getUnit().getMaterial());
            item.setInventoryId(inventory.getId());
            item.setReceivedQty(inventory.getQuantity().getTotalQty());
            item.setExpectedConsumeQty(BigDecimal.ZERO);
            returnDoc.addItem(item);
        }


        productionMaterialReturnRepository.save(returnDoc);

        schedule.setStockStatus(CompleteStatus.ONGOING);
        productionScheduleRepository.save(schedule);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(readOnly = true)
    public Page<ProductionMaterialReturnDto> query(ProductionMaterialReturnQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionMaterialReturn.class)
            .and(Objects.nonNull(query.getProductionScheduleId()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.productionScheduleId), query.getProductionScheduleId()))
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.factory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.status), query.getStatus()))
            .getSpec();
        var page = productionMaterialReturnRepository.findAll(spec, pageable);
        return page.map(productionMaterialReturnConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        productionMaterialReturnRepository.delete(returnDoc);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.PENDING);
        productionScheduleRepository.save(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto updateItems(Long id, List<ProductionMaterialReturnItemDto> itemDtos) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING || returnDoc.getStatus() == ProductionMaterialReturnStatus.CANCELED, "只有待完成或已撤销状态的核料单可修改明细");
        if (CollectionUtils.isEmpty(itemDtos)) {
            return productionMaterialReturnConverter.toDto(returnDoc);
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
        return productionMaterialReturnConverter.toDto(productionMaterialReturnRepository.save(returnDoc));
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto submit(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING || returnDoc.getStatus() == ProductionMaterialReturnStatus.CANCELED, "只有待完成或已撤销状态的核料单可提交");
        returnDoc.setStatus(ProductionMaterialReturnStatus.COMPLETED);
        productionMaterialReturnRepository.save(returnDoc);

        inventoryManager.confirmProductionMaterialReturn(returnDoc);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.COMPLETED);
        productionScheduleRepository.save(schedule);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto revoke(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        returnDoc.setStatus(ProductionMaterialReturnStatus.CANCELED);
        productionMaterialReturnRepository.save(returnDoc);

        inventoryManager.cancelProductionMaterialReturn(returnDoc);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.ONGOING);
        productionScheduleRepository.save(schedule);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionMaterialReturnDto> getById(Long id) {
        return productionMaterialReturnRepository.findById(id).map(productionMaterialReturnConverter::toDto);
    }
}
