package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.actions.MaterialPurchaseReceiptAction;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractEntryDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptDelivery;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseReceiptConverter {

    private final ActionManager actionManager;

    public MaterialPurchaseReceiptDto toDto(MaterialPurchaseReceipt receipt) {
        if (receipt == null) return null;
        var dto = BeanUtil.copyProperties(receipt, MaterialPurchaseReceiptDto.class,
            MaterialPurchaseReceipt.Fields.items, MaterialPurchaseReceipt.Fields.contract);
        dto.setSupplierId(Optional.ofNullable(receipt.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setSupplier(Optional.ofNullable(receipt.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        dto.setCustomerId(Optional.ofNullable(receipt.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setCustomer(Optional.ofNullable(receipt.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setContractId(Optional.ofNullable(receipt.getContract()).map(DomainRoot::getId).orElse(null));
        if (receipt.getContract() != null) {
            var contractVo = BeanUtil.copyProperties(receipt.getContract(), MaterialPurchaseContractVo.class);
            contractVo.setTotalAmountWithTax(receipt.getContract().getAmount().getTotalAmountWithTax());
            contractVo.setSupplierId(Optional.ofNullable(receipt.getContract().getSupplier()).map(DomainRoot::getId).orElse(null));
            contractVo.setCustomerId(Optional.ofNullable(receipt.getContract().getCustomer()).map(DomainRoot::getId).orElse(null));
            dto.setContractNo(contractVo.getNo());
            dto.setContract(contractVo);
        }
        dto.setItems(CollectionUtil.emptyIfNull(receipt.getItems()).stream().map(this::toItemDto).toList());
        dto.setDeliveryInfos(buildDeliveryInfos(receipt));
        dto.setAction(actionManager.getPermission(receipt, MaterialPurchaseReceiptAction.class));
        return dto;
    }

    public MaterialPurchaseContractEntryDto toContractEntryDto(MaterialPurchaseContractEntry entry) {
        if (entry == null) return null;
        return BeanUtil.copyProperties(entry, MaterialPurchaseContractEntryDto.class);
    }

    private MaterialPurchaseReceiptItemDto toItemDto(MaterialPurchaseReceiptItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialPurchaseReceiptItemDto.class,
            MaterialPurchaseReceiptItem.Fields.settlement);
        if (item.getContractEntry() != null) {
            dto.setContractEntryId(item.getContractEntry().getId());
        }
        if (item.getMaterial() != null) {
            dto.setMaterialId(item.getMaterial().getId());
            dto.setMaterial(BeanUtil.copyProperties(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplierId(item.getSupplier().getId());
            dto.setSupplier(BeanUtil.copyProperties(item.getSupplier(), SupplierVo.class));
        }
        if (item.getReceipt() != null) {
            dto.setReceiptId(item.getReceipt().getId());
            dto.setReceiptNo(item.getReceipt().getNo() != null ? item.getReceipt().getNo().toString() : null);
            dto.setReceiptBatchDate(item.getReceipt().getBatchDate());
        }
        if (item.getProductionMaterialRequest() != null) {
            dto.setProductionMaterialRequestId(item.getProductionMaterialRequest().getId());
            dto.setProductionMaterialRequest(BeanUtil.copyProperties(item.getProductionMaterialRequest(), ProductionMaterialRequestVo.class));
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

    private List<MaterialPurchaseReceiptDto.DeliveryInfo> buildDeliveryInfos(MaterialPurchaseReceipt receipt) {
        Map<Long, MaterialPurchaseReceiptDelivery> customDeliveryMap = CollectionUtil
            .emptyIfNull(receipt.getDeliveryInfos())
            .stream()
            .collect(Collectors.toMap(MaterialPurchaseReceiptDelivery::getFactoryId, Function.identity(), (a, b) -> a));

        Map<Long, MaterialPurchaseReceiptDto.DeliveryInfo> result = new LinkedHashMap<>();

        for (MaterialPurchaseReceiptItem item : CollectionUtil.emptyIfNull(receipt.getItems())) {
            var factory = item.getReceiveFactory();
            if (factory == null) continue;

            Long factoryId = factory.getId();
            if (result.containsKey(factoryId)) continue;

            var info = new MaterialPurchaseReceiptDto.DeliveryInfo();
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
