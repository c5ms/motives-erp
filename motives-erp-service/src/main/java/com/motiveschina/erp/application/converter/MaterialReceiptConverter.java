package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.actions.MaterialReceiptAction;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.PurchaseOrderEntryDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptDelivery;
import com.motiveschina.erp.domain.shipment.imp.MaterialImportOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MaterialReceiptConverter {

    private final ActionManager actionManager;
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final MaterialImportOrderRepository materialImportOrderRepository;

    public MaterialReceiptDto toDto(MaterialReceipt receipt) {
        if (receipt == null) return null;
        var dto = BeanUtil.copyProperties(receipt, MaterialReceiptDto.class,
            MaterialReceipt.Fields.items, MaterialReceipt.Fields.purchaseOrder);
        dto.setSupplierId(Optional.ofNullable(receipt.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setSupplier(Optional.ofNullable(receipt.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        dto.setCustomerId(Optional.ofNullable(receipt.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setCustomer(Optional.ofNullable(receipt.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setCompanyId(Optional.ofNullable(receipt.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setCompany(Optional.ofNullable(receipt.getCompany()).map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));
        dto.setPurchaseOrderId(Optional.ofNullable(receipt.getPurchaseOrder()).map(DomainRoot::getId).orElse(null));
        if (receipt.getPurchaseOrder() != null) {
            var orderVo = BeanUtil.copyProperties(receipt.getPurchaseOrder(), PurchaseOrderVo.class);
            orderVo.setTotalAmountWithTax(receipt.getPurchaseOrder().getAmount().getTotalAmountWithTax());
            orderVo.setSupplierId(Optional.ofNullable(receipt.getPurchaseOrder().getSupplier()).map(DomainRoot::getId).orElse(null));
            orderVo.setCustomerId(Optional.ofNullable(receipt.getPurchaseOrder().getCustomer()).map(DomainRoot::getId).orElse(null));
            dto.setPurchaseOrderId(receipt.getPurchaseOrder().getId());
            dto.setOrderNo(orderVo.getNo());
            dto.setPurchaseOrder(orderVo);
        }
        if (receipt.getPurchaseSettlement() != null) {
            dto.setPurchaseSettlement(BeanUtil.copyProperties(receipt.getPurchaseSettlement(), PurchaseSettlementVo.class));
        }
        dto.setShipmentOrderId(receipt.getShipmentOrderId());
        if (receipt.getShipmentOrderId() != null) {
            var shipmentOrder = shipmentOrderRepository.findById(receipt.getShipmentOrderId()).orElse(null);
            dto.setShipmentOrderNo(shipmentOrder != null && shipmentOrder.getNo() != null
                ? shipmentOrder.getNo().toString() : null);
        }
        dto.setImportOrderId(receipt.getImportOrderId());
        if (receipt.getImportOrderId() != null) {
            var importOrder = materialImportOrderRepository.findById(receipt.getImportOrderId()).orElse(null);
            dto.setImportOrderNo(importOrder != null && importOrder.getNo() != null
                ? importOrder.getNo().toString() : null);
        }
        dto.setItems(CollectionUtil.emptyIfNull(receipt.getItems()).stream().map(this::toBatchDto).toList());
        dto.setDeliveryInfos(buildDeliveryInfos(receipt));
        dto.setSettlementProgress(receipt.getSettlementProgress());
        dto.setAction(actionManager.getPermission(receipt, MaterialReceiptAction.class));
        return dto;
    }

    public PurchaseOrderEntryDto toContractEntryDto(PurchaseOrderEntry entry) {
        if (entry == null) return null;
        return BeanUtil.copyProperties(entry, PurchaseOrderEntryDto.class);
    }

    private MaterialBatchDto toBatchDto(MaterialBatch item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialBatchDto.class,
            MaterialBatch.Fields.purchaseSettlement);
        if (item.getPurchaseOrderEntry() != null) {
            dto.setPurchaseOrderEntryId(item.getPurchaseOrderEntry().getId());
        }
        if (item.getMaterial() != null) {
            dto.setMaterialId(item.getMaterial().getId());
            dto.setMaterial(BeanUtil.copyProperties(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplierId(item.getSupplier().getId());
            dto.setSupplier(BeanUtil.copyProperties(item.getSupplier(), SupplierVo.class));
        }
        if (item.getMaterialReceipt() != null) {
            dto.setMaterialReceiptId(item.getMaterialReceipt().getId());
            dto.setMaterialReceiptNo(item.getMaterialReceipt().getNo() != null ? item.getMaterialReceipt().getNo().toString() : null);
            dto.setMaterialReceiptBatchDate(item.getMaterialReceipt().getBatchDate());
        }
        if (item.getMaterialRequest() != null) {
            dto.setMaterialRequestId(item.getMaterialRequest().getId());
            dto.setMaterialRequest(BeanUtil.copyProperties(item.getMaterialRequest(), MaterialRequestVo.class));
        }
        if (item.getProductionSchedule() != null) {
            dto.setProductionScheduleId(item.getProductionSchedule().getId());
            dto.setProductionSchedule(BeanUtil.copyProperties(item.getProductionSchedule(), ProductionScheduleVo.class));
        }
        if (item.getReceiveFactory() != null) {
            dto.setReceiveFactoryId(item.getReceiveFactory().getId());
            dto.setReceiveFactory(BeanUtil.copyProperties(item.getReceiveFactory(), FactoryVo.class));
        }
        if (item.getCustomer() != null) {
            dto.setCustomerId(item.getCustomer().getId());
            dto.setCustomer(BeanUtil.copyProperties(item.getCustomer(), CustomerVo.class));
        }
        if (item.getStyle() != null) {
            dto.setStyleId(item.getStyle().getId());
            dto.setStyle(BeanUtil.copyProperties(item.getStyle(), StyleVo.class));
        }
        if (item.getBulkOrder() != null) {
            dto.setBulkOrderId(item.getBulkOrder().getId());
            dto.setBulkOrder(BeanUtil.copyProperties(item.getBulkOrder(), BulkOrderVo.class));
        }

        dto.setFees(Collections.emptyList());

        return dto;
    }

    private List<MaterialReceiptDto.DeliveryInfo> buildDeliveryInfos(MaterialReceipt receipt) {
        Map<Long, MaterialReceiptDelivery> customDeliveryMap = CollectionUtil
            .emptyIfNull(receipt.getDeliveryInfos())
            .stream()
            .collect(Collectors.toMap(MaterialReceiptDelivery::getFactoryId, Function.identity(), (a, b) -> a));

        Map<Long, MaterialReceiptDto.DeliveryInfo> result = new LinkedHashMap<>();

        for (MaterialBatch item : CollectionUtil.emptyIfNull(receipt.getItems())) {
            var factory = item.getReceiveFactory();
            if (factory == null) continue;

            Long factoryId = factory.getId();
            if (result.containsKey(factoryId)) continue;

            var info = new MaterialReceiptDto.DeliveryInfo();
            info.setFactoryId(factoryId);
            info.setFactoryName(factory.getShortName() != null ? factory.getShortName() : factory.getName());
            info.setDefaultAddress(factory.getAddress());
            info.setDefaultContact(factory.getWarehouseContact());
            info.setDefaultPhone(factory.getWarehouseContactPhone() != null ? factory.getWarehouseContactPhone() : factory.getPhone());

            var custom = customDeliveryMap.get(factoryId);
            if (custom != null) {
                info.setDeliveryAddress(custom.getDeliveryAddress());
                info.setDeliveryContact(custom.getDeliveryContact());
                info.setDeliveryPhone(custom.getDeliveryPhone());
            } else {
                info.setDeliveryAddress(info.getDefaultAddress());
                info.setDeliveryContact(info.getDefaultContact());
                info.setDeliveryPhone(info.getDefaultPhone());
            }

            result.put(factoryId, info);
        }

        return new ArrayList<>(result.values());
    }
}
