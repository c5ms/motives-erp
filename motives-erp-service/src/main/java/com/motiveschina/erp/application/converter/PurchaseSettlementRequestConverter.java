package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntryRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PurchaseSettlementRequestConverter {

    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderItemRepository settlementRequestOrderItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractEntryRepository materialPurchaseContractEntryRepository;

    public PurchaseSettlementDto toDto(SettlementRequest settlement) {
        if (settlement == null) {
            return null;
        }
        var settlementFee = settlement.getFee();
        var orders = settlementRequestOrderRepository.findBySettlementId(settlement.getId());
        var dto = BeanUtil.copyProperties(settlement, PurchaseSettlementDto.class)
            .setContractAmount(settlementFee != null ? settlementFee.getContractAmount() : null)
            .setTotalAmount(settlementFee != null ? settlementFee.getTotalAmount() : null)
            .setSettlementAmount(settlementFee != null ? settlementFee.getSettlementAmount() : null)
            .setOtherAmount(settlementFee != null ? settlementFee.getOtherAmount() : null)
            .setDeductionAmount(settlementFee != null ? settlementFee.getDeductionAmount() : null)
            .setAdditionAmount(settlementFee != null ? settlementFee.getAdditionAmount() : null)
            .setPaidAmount(settlementFee != null ? settlementFee.getPaidAmount() : null)
            .setOrders(CollectionUtils.isNotEmpty(orders) ? orders.stream().map(this::toOrderDto).toList() : Collections.emptyList());

        if (settlement.getPurchaseId() != null) {
            materialPurchaseContractRepository.findById(settlement.getPurchaseId()).ifPresent(contract -> {
                dto.setSupplier(Optional.ofNullable(contract.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
            });
        }
        if (settlement.getCustomer() != null) {
            dto.setCustomer(BeanUtil.copyProperties(settlement.getCustomer(), CustomerVo.class));
        }
        return dto;
    }

    public List<PurchaseSettlementItemDto> toItemDtos(SettlementRequest settlement, Long settlementOrderId) {
        if (settlement == null || CollectionUtils.isEmpty(settlement.getItems())) {
            return Collections.emptyList();
        }
        Map<Long, SettlementRequestOrderItem> orderItemMap = orderItemMapFor(settlementOrderId);
        return settlement.getItems().stream()
            .map(item -> toItemDto(settlement, item, orderItemMap))
            .toList();
    }

    public PurchaseSettlementItemDto toItemDto(SettlementRequest settlement, SettlementRequestItem item, Long settlementOrderId) {
        if (settlement == null || item == null) {
            return null;
        }
        return toItemDto(settlement, item, orderItemMapFor(settlementOrderId));
    }

    private Map<Long, SettlementRequestOrderItem> orderItemMapFor(Long settlementOrderId) {
        Map<Long, SettlementRequestOrderItem> orderItemMap = new HashMap<>();
        if (settlementOrderId != null) {
            settlementRequestOrderItemRepository.findByOrderId(settlementOrderId).forEach(orderItem -> {
                if (orderItem.getPurchaseItemId() != null) {
                    orderItemMap.put(orderItem.getPurchaseItemId(), orderItem);
                }
            });
        }
        return orderItemMap;
    }

    private PurchaseSettlementItemDto toItemDto(SettlementRequest settlement, SettlementRequestItem item,
                                                  Map<Long, SettlementRequestOrderItem> orderItemMap) {
        var entry = Optional.ofNullable(item.getPurchaseItemId())
            .flatMap(materialPurchaseContractEntryRepository::findById)
            .orElse(null);
        var dto = BeanUtil.copyProperties(item, PurchaseSettlementItemDto.class)
            .setSettlementId(settlement.getId())
            .setQuantity(entry != null ? entry.getPurchaseQty() : null)
            .setPrice(entry != null ? entry.getContractUnitPrice() : null)
            .setReceivedQty(entry != null ? entry.getSettledQty() : null)
            .setMaterial(entry != null && entry.getMaterial() != null ? toMaterialVo(entry.getMaterial()) : null)
            .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> BeanUtil.copyProperties(o, BulkOrderVo.class)).orElse(null));
        if (!orderItemMap.isEmpty() && item.getPurchaseItemId() != null) {
            var orderItem = orderItemMap.get(item.getPurchaseItemId());
            if (orderItem != null) {
                dto.setSettlementOrderItemId(orderItem.getId())
                    .setAdjustedPrice(orderItem.getPrice())
                    .setAdjustedQuantity(orderItem.getQuantity())
                    .setAdjustedRemark(orderItem.getRemark());
            }
        }
        return dto;
    }

    public SettlementRequestOrderDto toOrderDto(SettlementRequestOrder order) {
        if (order == null) {
            return null;
        }
        var fee = order.getFee();
        return BeanUtil.copyProperties(order, SettlementRequestOrderDto.class)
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
        return BeanUtil.copyProperties(detail, SettlementRequestOrderFeeDetailDto.class)
            .setSettlementOrderItemId(detail.getSettlementRequestOrderItem() != null ? detail.getSettlementRequestOrderItem().getId() : null);
    }

    public List<BulkOrderVo> toBulkOrderVo(List<Long> bulkOrderIds) {
        if (bulkOrderIds == null || bulkOrderIds.isEmpty()) {
            return Collections.emptyList();
        }
        var bulkOrders = bulkOrderRepository.findAllById(bulkOrderIds);
        return bulkOrders.stream().map(o -> BeanUtil.copyProperties(o, BulkOrderVo.class)).toList();
    }

    private MaterialVo toMaterialVo(com.motiveschina.erp.domain.sys.material.Material material) {
        if (material == null) return null;
        return BeanUtil.copyProperties(material, MaterialVo.class);
    }
}
