package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkOrderItemDto;
import com.motiveschina.erp.application.model.dto.BulkOrderSampleDto;
import com.motiveschina.erp.application.model.vo.BulkBudgetVo;
import com.motiveschina.erp.application.model.vo.BulkOrderItemVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.BulkBomVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.QuotationItemVo;
import com.motiveschina.erp.application.model.vo.TechnicManualVo;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetRepository;
import com.motiveschina.erp.domain.bulk.order.*;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.shared.no.No;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkOrderConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final BulkOrderItemRepository bulkOrderItemRepository;
    private final BulkQuotationRepository bulkQuotationRepository;
    private final BulkBomRepository bulkBomRepository;
    private final BulkBudgetRepository bulkBudgetRepository;
    private final CustomerConverter customerConverter;
    private final TechnicManualConverter technicManualConverter;
    private final FactoryConverter factoryConverter;

    public Optional<BulkOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkOrderRepository.findById(id).map(this::toDto);
    }

    public Optional<BulkOrderDto> toDtoByNo(No no) {
        return bulkOrderRepository.findByNo(no).map(this::toDto);
    }

    public BulkOrderDto toDto(BulkOrder bulkOrder) {
        if (bulkOrder == null) {
            return null;
        }
        return BulkOrderDto.builder()
            .id(bulkOrder.getId())
            .version(bulkOrder.getVersion())
            .no(bulkOrder.getNo())
            .orderDate(bulkOrder.getOrderDate())
            .styleNo(bulkOrder.getStyleNo())
            .styleDescription(bulkOrder.getStyleDescription())
            .customerOrderNo(bulkOrder.getCustomerOrderNo())
            .customerOrderItemNo(bulkOrder.getCustomerOrderItemNo())
            .quotationStatus(bulkOrder.getQuotationStatus())
            .budgetStatus(bulkOrder.getBudgetStatus())
            .quotationCost(bulkOrder.getQuotationCost())
            .quotationPrice(bulkOrder.getQuotationPrice())
            .quotationGp(bulkOrder.getQuotationGp())
            .budgetCost(bulkOrder.getBudgetCost())
            .budgetGp(bulkOrder.getBudgetGp())
            .scheduleStatus(bulkOrder.getScheduleStatus())
            .unitPrice(bulkOrder.getUnitPrice())
            .deliveryDate(bulkOrder.getDeliveryDate())
            .deliveryAddress(bulkOrder.getDeliveryAddress())
            .image(bulkOrder.getImage())
            .customerId(bulkOrder.getCustomer() != null ? bulkOrder.getCustomer().getId() : null)
            .customer(customerConverter.toVo(bulkOrder.getCustomer() != null ? bulkOrder.getCustomer().getId() : null).orElse(null))
            .quotationId(bulkOrder.getQuotationId())
            .quotationItemId(bulkOrder.getQuotationItemId())
            .quotation(toQuotationItemVo(bulkOrder.getQuotationId(), bulkOrder.getQuotationItemId()))
            .bomId(bulkOrder.getBomId())
            .bom(toBulkPlanVo(bulkOrder.getBomId()))
            .budgetId(bulkOrder.getBudgetId())
            .budget(toBulkBudgetVo(bulkOrder.getBudgetId()))
            .technicId(bulkOrder.getTechnicId())
            .technic(toTechnicManualVo(bulkOrder.getTechnicId()))
            .productName(bulkOrder.getProductName())
            .currency(bulkOrder.getCurrency())
            .unit(bulkOrder.getUnit())
            .sizes(bulkOrder.getSizes())
            .color(bulkOrder.getColor())
            .totalQuantity(bulkOrder.getTotalQuantity())
            .season(bulkOrder.getSeason())
            .incoterms(bulkOrder.getIncoterms())
            .paymentMethod(bulkOrder.getPaymentMethod())
            .mainFabric(bulkOrder.getMainFabric())
            .mainComposition(bulkOrder.getMainComposition())
            .factoryId(bulkOrder.getFactory() != null ? bulkOrder.getFactory().getId() : null)
            .factory(bulkOrder.getFactory() != null ? factoryConverter.toVo(bulkOrder.getFactory().getId()).orElse(null) : null)
            .status(bulkOrder.getStatus())
            .remark(bulkOrder.getRemark())
            .items(toItemDtos(bulkOrder.getItems()))
            .samples(toSampleDtos(bulkOrder.getItems()))
            .createAt(bulkOrder.getCreateAt())
            .updateAt(bulkOrder.getUpdateAt())
            .build();
    }

    private List<BulkOrderItemDto> toItemDtos(List<BulkOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .filter(item -> item.getType() == BulkOrderItemType.PRODUCT)
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public BulkOrderItemDto toItemDto(BulkOrderItem item) {
        if (item == null) {
            return null;
        }
        return BulkOrderItemDto.builder()
            .id(item.getId())
            .type(item.getType())
            .size(item.getSize())
            .originalQuantity(item.getOriginalQuantity())
            .cuttingQuantity(item.getCuttingQuantity())
            .cuttingRate(item.getCuttingRate())
            .totalQuantity(item.getTotalQuantity())
            .remark(item.getRemark())
            .build();
    }

    private List<BulkOrderSampleDto> toSampleDtos(List<BulkOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .filter(item -> item.getType() == BulkOrderItemType.SAMPLE)
            .map(this::toSampleDto)
            .collect(Collectors.toList());
    }

    public BulkOrderSampleDto toSampleDto(BulkOrderItem item) {
        if (item == null) {
            return null;
        }
        return BulkOrderSampleDto.builder()
            .id(item.getId())
            .type(item.getType())
            .name(item.getName())
            .deliveryTime(item.getDeliveryTime())
            .remark(item.getRemark())
            .size(item.getSize())
            .originalQuantity(item.getOriginalQuantity())
            .isCharge(item.getIsCharge())
            .build();
    }

    public Optional<BulkOrderVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkOrderRepository.findById(id).map(this::toVo);
    }

    public BulkOrderVo toVo(BulkOrder bulkOrder) {
        if (bulkOrder == null) {
            return null;
        }
        return BulkOrderVo.builder()
            .id(bulkOrder.getId())
            .no(bulkOrder.getNo())
            .unitPrice(bulkOrder.getUnitPrice())
            .currency(bulkOrder.getCurrency())
            .customerOrderNo(bulkOrder.getCustomerOrderNo())
            .customerOrderItemNo(bulkOrder.getCustomerOrderItemNo())
            .styleNo(bulkOrder.getStyleNo())
            .color(bulkOrder.getColor())
            .styleDescription(bulkOrder.getStyleDescription())
            .orderDate(bulkOrder.getOrderDate())
            .deliveryDate(bulkOrder.getDeliveryDate())
            .totalQuantity(bulkOrder.getTotalQuantity())
            .unit(bulkOrder.getUnit())
            .build();
    }

    public Optional<BulkOrderItemVo> toItemVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkOrderItemRepository.findById(id).map(this::toItemVo);
    }

    public BulkOrderItemVo toItemVo(BulkOrderItem item) {
        if (item == null) {
            return null;
        }
        return BulkOrderItemVo.builder()
            .id(item.getId())
            .size(item.getSize())
            .totalQuantity(item.getTotalQuantity())
            .remark(item.getRemark())
            .build();
    }


    private QuotationItemVo toQuotationItemVo(Long quotationId, Long quotationItemId) {
        if (quotationId == null || quotationItemId == null) {
            return null;
        }
        return bulkQuotationRepository.findById(quotationId)
            .flatMap(quotation -> quotation.getItems().stream()
                .filter(item -> item.getId() != null && item.getId().equals(quotationItemId))
                .findFirst()
                .map(item -> QuotationItemVo.builder()
                    .id(item.getId())
                    .quotationNo(quotation.getNo() != null ? quotation.getNo().toString() : null)
                    .no(item.getNo())
                    .color(item.getColor())
                    .qty(item.getQty())
                    .unitCost(item.getUnitCost())
                    .unitPrice(item.getUnitPrice())
                    .gp(item.getGp())
                    .currency(item.getCurrency())
                    .isReturn(item.getIsReturn())
                    .incoterms(item.getIncoterms())
                    .remark(item.getRemark())
                    .build()))
            .orElse(null);
    }

    private BulkBomVo toBulkPlanVo(Long bulkPlanId) {
        if (bulkPlanId == null) {
            return null;
        }
        return bulkBomRepository.findById(bulkPlanId)
            .map(plan -> BulkBomVo.builder()
                .id(plan.getId())
                .no(plan.getNo())
                .build())
            .orElse(null);
    }

    private BulkBudgetVo toBulkBudgetVo(Long bulkBudgetId) {
        if (bulkBudgetId == null) {
            return null;
        }
        return bulkBudgetRepository.findById(bulkBudgetId)
            .map(budget -> BulkBudgetVo.builder()
                .id(budget.getId())
                .no(budget.getNo())
                .build())
            .orElse(null);
    }

    private TechnicManualVo toTechnicManualVo(Long technicManualId) {
        if (technicManualId == null) {
            return null;
        }
        return technicManualConverter.toVo(technicManualId).orElse(null);
    }
}

