package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.production.contract.ProductionContractItem;
import org.modelmapper.ModelMapper;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import com.motiveschina.erp.domain.production.contract.ProductionContractRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor

public class ProductionSettlementRequestConverter {

    private final SettlementRequestOrderRepository settlementRequestOrderRepository;
    private final SettlementRequestOrderItemRepository settlementRequestOrderItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final ModelMapper modelMapper;
    private final ProductionContractRepository productionContractRepository;

    public ProductionSettlementDto toDto(SettlementRequest settlement) {
        if (settlement == null) {
            return null;
        }
        var settlementFee = settlement.getFee();
        var dto = new ProductionSettlementDto()
            .setId(settlement.getId())
            .setVersion(settlement.getVersion())
            .setProductionId(settlement.getProductionId())
            .setProductionContractNo(settlement.getProductionContractNo())
            .setProductionCustomContractNo(settlement.getProductionCustomContractNo())
            .setType(settlement.getType())
            .setContractAmount(settlementFee.getContractAmount())
            .setTotalAmount(settlementFee.getTotalAmount())
            .setSettlementAmount(settlementFee.getSettlementAmount())
            .setOtherAmount(settlementFee.getOtherAmount())
            .setDeductionAmount(settlementFee.getDeductionAmount())
            .setAdditionAmount(settlementFee.getAdditionAmount())
            .setPaidAmount(settlementFee.getPaidAmount())
            .setStatus(settlement.getStatus())
            .setCurrency(settlement.getCurrency())
            .setPaymentMethod(settlement.getPaymentMethod())
            .setOtherFeeSettled(settlement.getOtherFeeSettled())
            .setCreateAt(settlement.getCreateAt())
            .setUpdateAt(settlement.getUpdateAt());

        if (settlement.getProductionId() != null) {
            productionContractRepository.findById(settlement.getProductionId()).ifPresent(contract -> {
                var factoryId = contract.getFactory() != null ? contract.getFactory().getId() : null;
                dto.setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
            });
        }
        if (settlement.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(settlement.getCustomer(), CustomerVo.class));
        }
        List<SettlementRequestOrder> orders = settlementRequestOrderRepository.findBySettlementId(settlement.getId());
        dto.setOrders(CollectionUtils.isNotEmpty(orders) ? orders.stream().map(this::toOrderDto).toList() : Collections.emptyList());

        return dto;
    }

    public List<ProductionSettlementItemDto> toItemDtos(SettlementRequest settlement, Long settlementOrderId) {
        if (settlement == null || CollectionUtils.isEmpty(settlement.getItems())) {
            return Collections.emptyList();
        }

        java.util.Map<Long, SettlementRequestOrderItem> orderItemMap = new HashMap<>();
        if (settlementOrderId != null) {
            var orderItems = settlementRequestOrderItemRepository.findByOrderId(settlementOrderId);
            orderItems.forEach(orderItem -> {
                if (orderItem.getProductionItemId() != null) {
                    orderItemMap.put(orderItem.getProductionItemId(), orderItem);
                }
            });
        }

        var productionContract = settlement.getProductionId() != null ? productionContractRepository.findById(settlement.getProductionId()).orElse(null) : null;
        var itemsMap = productionContract != null && CollectionUtils.isNotEmpty(productionContract.getItems())
            ? productionContract.getItems().stream().collect(Collectors.toMap(ProductionContractItem::getId, item -> item))
            : Collections.<Long, ProductionContractItem>emptyMap();

        return settlement.getItems().stream()
            .map(item -> {
                var productionItem = Optional.ofNullable(item.getProductionItemId())
                    .map(itemsMap::get)
                    .orElse(null);

                var dto = new ProductionSettlementItemDto()
                    .setId(item.getId())
                    .setSettlementId(settlement.getId())
                    .setBulkOrderId(item.getBulkOrderId())
                    .setProductionItemId(item.getProductionItemId())
                    .setSettledQuantity(item.getSettledQuantity())
                    .setQuantity(productionItem != null ? BigDecimal.valueOf(productionItem.getQuantity()) : null)
                    .setPrice(productionItem != null ? productionItem.getUnitPrice() : null)
                    .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null));

                if (settlementOrderId != null && item.getProductionItemId() != null) {
                    var orderItem = orderItemMap.get(item.getProductionItemId());
                    if (orderItem != null) {
                        dto.setSettlementOrderItemId(orderItem.getId())
                            .setAdjustedPrice(orderItem.getPrice())
                            .setAdjustedQuantity(orderItem.getQuantity())
                            .setAdjustedRemark(orderItem.getRemark());
                    }
                }

                return dto;
            })
            .toList();
    }

    public SettlementRequestOrderDto toOrderDto(SettlementRequestOrder order) {
        if (order == null) {
            return null;
        }
        var fee = order.getFee();
        return new SettlementRequestOrderDto()
            .setId(order.getId())
            .setVersion(order.getVersion())
            .setNo(order.getNo() != null ? order.getNo().toString() : null)
            .setSettlementId(order.getSettlementRequest() != null ? order.getSettlementRequest().getId() : null)
            .setPaymentOrderId(order.getPaymentOrderId())
            .setType(order.getType())
            .setTotalAmount(fee != null ? fee.getTotalAmount() : null)
            .setAmount(fee != null ? fee.getAmount() : null)
            .setOtherAmount(fee != null ? fee.getOtherAmount() : null)
            .setDeductionAmount(fee != null ? fee.getDeductionAmount() : null)
            .setAdditionAmount(fee != null ? fee.getAdditionAmount() : null)
            .setCurrency(order.getCurrency())
            .setPaymentMethod(order.getPaymentMethod())
            .setStatus(order.getStatus())
            .setHasOtherFee(order.getHasOtherFee())
            .setRemark(order.getRemark())
            .setCreateAt(order.getCreateAt())
            .setUpdateAt(order.getUpdateAt());
    }

    public SettlementRequestOrderFeeDetailDto toFeeDetailDto(SettlementRequestOrderFeeDetail detail) {
        if (detail == null) {
            return null;
        }
        return new SettlementRequestOrderFeeDetailDto()
            .setId(detail.getId())
            .setVersion(detail.getVersion())
            .setSettlementOrderId(detail.getSettlementOrderId())
            .setSettlementOrderItemId(detail.getSettlementRequestOrderItem() != null ? detail.getSettlementRequestOrderItem().getId() : null)
            .setBulkOrderId(detail.getBulkOrderId())
            .setName(detail.getName())
            .setType(detail.getType())
            .setFee(detail.getFee())
            .setRemark(detail.getRemark());
    }

    public List<BulkOrderVo> toBulkOrderVo(List<Long> bulkOrderIds) {
        if (bulkOrderIds == null || bulkOrderIds.isEmpty()) {
            return Collections.emptyList();
        }
        var bulkOrders = bulkOrderRepository.findAllById(bulkOrderIds);
        return bulkOrders.stream().map(o -> modelMapper.map(o, BulkOrderVo.class)).toList();
    }

    public List<ProductionSettlementOtherFeeDto> toOtherFeeDtos(List<ProductionContractItemFee> otherFees, Long settlementId) {
        if (otherFees == null || otherFees.isEmpty()) {
            return Collections.emptyList();
        }
        return otherFees.stream()
            .map(fee -> {
                var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null);
                return new ProductionSettlementOtherFeeDto()
                    .setId(fee.getId())
                    .setSettlementId(settlementId)
                    .setFeeType(fee.getFeeType())
                    .setAmount(fee.getAmount())
                    .setOtherFeeDesc(fee.getRemark())
                    .setBulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null);
            })
            .toList();
    }
}

