package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractEntryRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractFee;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseSettlementRequestConverter {

    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderItemRepository settlementRequestOrderItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractEntryRepository materialPurchaseContractEntryRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final ModelMapper modelMapper;

    public PurchaseSettlementDto toDto(SettlementRequest settlement) {
        if (settlement == null) {
            return null;
        }
        var settlementFee = settlement.getFee();
        var orders = settlementRequestOrderRepository.findBySettlementId(settlement.getId());
        var dto = modelMapper.map(settlement, PurchaseSettlementDto.class)
            .setContractAmount(settlementFee != null ? settlementFee.getContractAmount() : null)
            .setTotalAmount(settlementFee != null ? settlementFee.getTotalAmount() : null)
            .setSettlementAmount(settlementFee != null ? settlementFee.getSettlementAmount() : null)
            .setOtherAmount(settlementFee != null ? settlementFee.getOtherAmount() : null)
            .setDeductionAmount(settlementFee != null ? settlementFee.getDeductionAmount() : null)
            .setAdditionAmount(settlementFee != null ? settlementFee.getAdditionAmount() : null)
            .setPaidAmount(settlementFee != null ? settlementFee.getPaidAmount() : null)
            .setOrders(CollectionUtils.isNotEmpty(orders) ? orders.stream().map(this::toOrderDto).collect(Collectors.toList()) : Collections.emptyList());

        if (settlement.getPurchaseId() != null) {
            materialPurchaseContractRepository.findById(settlement.getPurchaseId()).ifPresent(contract -> {
                var supplierId = contract.getSupplier() != null ? contract.getSupplier().getId() : null;
                dto.setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
            });
        }
        if (settlement.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(settlement.getCustomer(), CustomerVo.class));
        }
        return dto;
    }

    public List<PurchaseSettlementItemDto> toItemDtos(SettlementRequest settlement, Long settlementOrderId) {
        if (settlement == null || CollectionUtils.isEmpty(settlement.getItems())) {
            return Collections.emptyList();
        }
        java.util.Map<Long, SettlementRequestOrderItem> orderItemMap = new HashMap<>();
        if (settlementOrderId != null) {
            settlementRequestOrderItemRepository.findByOrderId(settlementOrderId).forEach(orderItem -> {
                if (orderItem.getPurchaseItemId() != null) {
                    orderItemMap.put(orderItem.getPurchaseItemId(), orderItem);
                }
            });
        }

        return settlement.getItems().stream()
            .map(item -> {
                var entry = Optional.ofNullable(item.getPurchaseItemId())
                    .flatMap(materialPurchaseContractEntryRepository::findById)
                    .orElse(null);
                var dto = modelMapper.map(item, PurchaseSettlementItemDto.class)
                    .setSettlementId(settlement.getId())
                    .setQuantity(entry != null ? entry.getQuantity() : null)
                    .setPrice(entry != null ? entry.getUnitPrice() : null)
                    .setMaterial(entry != null && entry.getMaterial() != null ? toMaterialVo(entry.getMaterial()) : null)
                    .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null));
                if (settlementOrderId != null && item.getPurchaseItemId() != null) {
                    var orderItem = orderItemMap.get(item.getPurchaseItemId());
                    if (orderItem != null) {
                        dto.setSettlementOrderItemId(orderItem.getId())
                            .setAdjustedPrice(orderItem.getPrice())
                            .setAdjustedQuantity(orderItem.getQuantity())
                            .setAdjustedRemark(orderItem.getRemark());
                    }
                }
                return dto;
            })
            .collect(Collectors.toList());
    }

    public SettlementRequestOrderDto toOrderDto(SettlementRequestOrder order) {
        if (order == null) {
            return null;
        }
        var fee = order.getFee();
        return modelMapper.map(order, SettlementRequestOrderDto.class)
            .setNo(order.getNo() != null ? order.getNo().toString() : null)
            .setSettlementId(order.getSettlementRequest() != null ? order.getSettlementRequest().getId() : null)
            .setTotalAmount(fee != null ? fee.getTotalAmount() : null)
            .setAmount(fee != null ? fee.getAmount() : null)
            .setOtherAmount(fee != null ? fee.getOtherAmount() : null)
            .setDeductionAmount(fee != null ? fee.getDeductionAmount() : null)
            .setAdditionAmount(fee != null ? fee.getAdditionAmount() : null);
    }

    public SettlementRequestOrderFeeDetailDto toFeeDetailDto(SettlementRequestOrderFeeDetail detail) {
        if (detail == null) {
            return null;
        }
        return modelMapper.map(detail, SettlementRequestOrderFeeDetailDto.class)
            .setSettlementOrderItemId(detail.getSettlementRequestOrderItem() != null ? detail.getSettlementRequestOrderItem().getId() : null);
    }

    public List<BulkOrderVo> toBulkOrderVo(List<Long> bulkOrderIds) {
        if (bulkOrderIds == null || bulkOrderIds.isEmpty()) {
            return Collections.emptyList();
        }
        var bulkOrders = bulkOrderRepository.findAllById(bulkOrderIds);
        return bulkOrders.stream().map(o -> modelMapper.map(o, BulkOrderVo.class)).toList();
    }

    public List<PurchaseSettlementOtherFeeDto> toOtherFeeDtos(List<MaterialPurchaseContractFee> otherFees, Long settlementId) {
        if (otherFees == null || otherFees.isEmpty()) {
            return Collections.emptyList();
        }
        return otherFees.stream()
            .map(fee -> {
                var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null);
                return modelMapper.map(fee, PurchaseSettlementOtherFeeDto.class)
                    .setSettlementId(settlementId)
                    .setOtherFeeDesc(fee.getRemark())
                    .setBulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null);
            })
            .collect(Collectors.toList());
    }

    private MaterialVo toMaterialVo(com.motiveschina.erp.domain.sys.material.Material material) {
        if (material == null) return null;
        var supplierId = material.getSupplier() != null ? material.getSupplier().getId() : null;
        var customerId = material.getCustomer() != null ? material.getCustomer().getId() : null;
        return modelMapper.map(material, MaterialVo.class)
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
    }
}

