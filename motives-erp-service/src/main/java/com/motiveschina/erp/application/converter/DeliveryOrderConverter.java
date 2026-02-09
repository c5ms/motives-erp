package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryOrderBudgetDto;
import com.motiveschina.erp.application.model.dto.DeliveryOrderDto;
import com.motiveschina.erp.application.model.dto.DeliveryOrderItemDto;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.common.shipment.TransportType;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrder;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrderBudget;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrderItem;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrderRepository;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.shared.model.PartnerInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeliveryOrderConverter {

    private final DeliveryOrderRepository deliveryOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;

    public Optional<DeliveryOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return deliveryOrderRepository.findById(id).map(this::toDto);
    }

    public DeliveryOrderDto toDto(DeliveryOrder order) {
        if (order == null) {
            return null;
        }
        var customerConverter = cn.hutool.extra.spring.SpringUtil.getBean(CustomerConverter.class);
        List<DeliveryOrderItemDto> itemDtos = order.getItems() == null ? Collections.emptyList()
            : order.getItems().stream().map(this::toItemDto).toList();

        return DeliveryOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .invoiceNos(order.getInvoiceNos())
            .deliveryType(order.getDeliveryType())
            .productNameCn(order.getProductNameCn())
            .productNameEn(order.getProductNameEn())
            .shipper(toPartnerInfoDto(order.getShipper()))
            .consignee(toPartnerInfoDto(order.getConsignee()))
            .notifier(toPartnerInfoDto(order.getNotifier()))
            .originPort(order.getOriginPort())
            .destinationPort(order.getDestinationPort())
            .quantity(order.getQuantity())
            .grossWeight(order.getGrossWeight())
            .arrivalDate(order.getArrivalDate())
            .departureDate(order.getDepartureDate())
            .boxes(order.getBoxes())
            .volume(order.getVolume())
            .paymentMethod(order.getPaymentMethod())
            .transportType(order.getTransportType())
            .incoterms(order.getIncoterms())
            .isSplitDeclaration(order.getIsSplitDeclaration())
            .isCombinedBill(order.getIsCombinedBill())
            .packingDate(order.getPackingDate())
            .packingType(order.getPackingType())
            .packingQuantity(order.getPackingQuantity())
            .packingMethod(order.getPackingMethod())
            .packingPacking(order.getPackingPacking())
            .loadingContact(order.getLoadingContact())
            .loadingPhone(order.getLoadingPhone())
            .costBearer(order.getCostBearer())
            .totalAmount(order.getTotalAmount())
            .currency(order.getCurrency())
            .remark(order.getRemark())
            .status(order.getStatus())
            .items(itemDtos)
            .budgets(toBudgetDtos(order.getBudgets()))
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .build();
    }

    private DeliveryOrderItemDto toItemDto(DeliveryOrderItem item) {
        if (item == null) {
            return null;
        }
        String bulkShipmentNo = null;
        String invoiceNo = null;
        List<String> productNames = null;
        List<String> styleNos = null;
        LocalDate actualShipDate = null;
        TransportType transportType = null;
        String incoterms = null;
        if (item.getBulkShipmentId() != null) {
            var shipmentOpt = bulkShipmentRepository.findById(item.getBulkShipmentId());
            if (shipmentOpt.isPresent()) {
                var s = shipmentOpt.get();
                bulkShipmentNo = s.getNo() != null ? s.getNo().toString() : null;
                invoiceNo = s.getInvoiceNo();
                productNames = s.getProductNames();
                styleNos = s.getStyleNos();
                actualShipDate = s.getActualShipDate();
                transportType = s.getTransportType();
                incoterms = s.getIncoterms();
            }
        }
        String deliveryRequestNo = item.getDeliveryRequestId() == null ? null
            : deliveryRequestRepository.findById(item.getDeliveryRequestId())
                .map(r -> String.valueOf(r.getId()))
                .orElse(null);
        return DeliveryOrderItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .deliveryOrderId(item.getDeliveryOrder() != null ? item.getDeliveryOrder().getId() : null)
            .bulkShipmentId(item.getBulkShipmentId())
            .deliveryRequestId(item.getDeliveryRequestId())
            .deliveryRequestNo(deliveryRequestNo)
            .bulkShipmentNo(bulkShipmentNo)
            .invoiceNo(invoiceNo)
            .productNames(productNames)
            .styleNos(styleNos)
            .actualShipDate(actualShipDate)
            .transportType(transportType)
            .incoterms(incoterms)
            .quantity(item.getQuantity())
            .grossWeight(item.getGrossWeight())
            .netWeight(item.getNetWeight())
            .boxes(item.getBoxes())
            .length(item.getLength())
            .width(item.getWidth())
            .height(item.getHeight())
            .volume(item.getVolume())
            .remark(item.getRemark())
            .build();
    }

    private List<DeliveryOrderBudgetDto> toBudgetDtos(List<DeliveryOrderBudget> budgets) {
        if (budgets == null || budgets.isEmpty()) {
            return Collections.emptyList();
        }
        return budgets.stream().map(this::toBudgetDto).toList();
    }

    private DeliveryOrderBudgetDto toBudgetDto(DeliveryOrderBudget b) {
        if (b == null) {
            return null;
        }
        return DeliveryOrderBudgetDto.builder()
            .id(b.getId())
            .version(b.getVersion())
            .deliveryOrderId(b.getDeliveryOrder() != null ? b.getDeliveryOrder().getId() : null)
            .feeType(b.getFeeType())
            .currency(b.getCurrency())
            .expectedAmount(b.getExpectedAmount())
            .remark(b.getRemark())
            .status(b.getStatus())
            .build();
    }

    private DeliveryOrderDto.PartnerInfoDto toPartnerInfoDto(PartnerInfo info) {
        if (info == null) {
            return null;
        }
        return DeliveryOrderDto.PartnerInfoDto.builder()
            .type(info.getType())
            .id(info.getId())
            .name(info.getName())
            .phone(info.getPhone())
            .address(info.getAddress())
            .build();
    }
}
