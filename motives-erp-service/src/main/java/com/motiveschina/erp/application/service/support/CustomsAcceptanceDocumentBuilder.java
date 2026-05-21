package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.application.model.dto.CustomsAcceptanceFileDto;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.singwindow.CusDeclareGood;
import com.motiveschina.erp.domain.shipment.singwindow.CusDeclareHead;
import com.motiveschina.erp.domain.shipment.singwindow.CusDeclareHeadRepository;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptance;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptanceFile;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CustomsAcceptanceDocumentBuilder {

    private final ShipmentOrderRepository shipmentOrderRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final CusDeclareHeadRepository cusDeclareHeadRepository;
    private final CustomsAcceptanceExportAggregator customsAcceptanceExportAggregator;

    public String buildMaterialGroupKey(Long acceptanceId, ShipmentOrder shipmentOrder, MaterialShipment shipment) {
        var invoiceNo = Optional.ofNullable(shipmentOrder.getInvoiceNo()).orElse("");
        var split = Optional.ofNullable(shipment.getSplitLabel()).orElse("");
        return acceptanceId + ":MATERIAL:" + invoiceNo + ":" + split;
    }

    public String buildBulkGroupKey(Long acceptanceId, BulkShipment shipment) {
        Long emlHeadId = shipment.getEmlHead() != null ? shipment.getEmlHead().getId() : null;
        if (emlHeadId == null) {
            return acceptanceId + ":BULK:";
        }
        return acceptanceId + ":BULK:" + emlHeadId;
    }

    public Map<String, List<MaterialShipment>> buildMaterialGroups(Long acceptanceId) {
        var requests = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);
        var requestMap = requests.stream()
            .filter(r -> r.getId() != null)
            .collect(Collectors.toMap(ShipmentOrder::getId, Function.identity()));
        var requestIds = requestMap.keySet();
        Map<String, List<MaterialShipment>> groups = new HashMap<>();
        for (Long rid : requestIds) {
            var req = requestMap.get(rid);
            var shipments = materialShipmentRepository.findByShipmentOrderId(rid);
            for (var s : shipments) {
                var key = buildMaterialGroupKey(acceptanceId, req, s);
                groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
            }
        }
        return groups;
    }

    public Map<String, List<BulkShipment>> buildBulkGroups(Long acceptanceId) {
        var requests = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);
        var requestIds = requests.stream().map(ShipmentOrder::getId).filter(r -> r != null).toList();
        if (requestIds.isEmpty()) return new HashMap<>();
        var shipments = bulkShipmentRepository.findByShipmentOrderIdIn(requestIds);
        Map<String, List<BulkShipment>> groups = new HashMap<>();
        for (var s : shipments) {
            var key = buildBulkGroupKey(acceptanceId, s);
            if (key == null) continue;
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }
        return groups;
    }

    public CustomsAcceptanceFileDto buildFileDtoFromMaterialGroup(List<MaterialShipment> group) {
        if (group == null || group.isEmpty()) return null;
        var first = group.get(0);
        var request = shipmentOrderRepository.require(first.getShipmentOrderId());
        var dto = new CustomsAcceptanceFileDto();
        dto.setCustomsAcceptanceId(request.getCustomsAcceptanceId());
        dto.setGoodType(GoodType.MATERIAL);
        dto.setGroupInvoiceNo(request.getInvoiceNo());
        dto.setGroupSplitLabel(first.getSplitLabel());
        dto.setGroupEmlHeadId(first.getEmlHead() != null ? first.getEmlHead().getId() : null);
        dto.setInvoiceNo(request.getInvoiceNo());
        return dto;
    }

    public CustomsAcceptanceFileDto buildFileDtoFromBulkGroup(List<BulkShipment> group) {
        if (group == null || group.isEmpty()) return null;
        var first = group.get(0);
        var dto = new CustomsAcceptanceFileDto();
        dto.setCustomsAcceptanceId(first.getCustomsAcceptanceId());
        dto.setGoodType(GoodType.BULK);
        dto.setGroupInvoiceNo(first.getInvoiceNo());
        dto.setGroupSplitLabel(null);
        dto.setGroupEmlHeadId(first.getEmlHead() != null ? first.getEmlHead().getId() : null);
        dto.setInvoiceNo(first.getInvoiceNo());
        return dto;
    }

    public String docKey(String sourceType, String groupInvoiceNo, String groupSplitLabel, Long groupEmlHeadId) {
        return (sourceType != null ? sourceType : "") + "|"
               + (groupInvoiceNo != null ? groupInvoiceNo : "") + "|"
               + (groupSplitLabel != null ? groupSplitLabel : "") + "|"
               + (groupEmlHeadId != null ? groupEmlHeadId : 0L);
    }

    public Map<String, CustomsAcceptanceFile> buildFileDocMap(List<CustomsAcceptanceFile> docs) {
        Map<String, CustomsAcceptanceFile> docMap = new HashMap<>();
        for (var d : docs) {
            String sourceType = d.getGoodType() != null ? d.getGoodType().name() : null;
            docMap.put(docKey(sourceType, d.getGroupInvoiceNo(), d.getGroupSplitLabel(), d.getGroupEmlHeadId()), d);
        }
        return docMap;
    }

    public CusDeclareHead buildCusDeclareHeadFromMaterialGroup(
        CustomsAcceptance customsAcceptance,
        List<MaterialShipment> group,
        List<ShipmentOrder> shipmentOrders
    ) {
        if (group == null || group.isEmpty()) {
            return new CusDeclareHead();
        }
        List<MaterialExportAgg> aggs = customsAcceptanceExportAggregator.buildMaterialExportAggs(group);
        var first = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var request = shipmentOrderRepository.require(first.getShipmentOrderId());
        var supplier = first.getSupplier();
        var head = new CusDeclareHead();
        head.setInvNo(request.getInvoiceNo());
        head.setTradeName(supplier != null ? supplier.getName() : null);
        head.setFeeCurr(customsAcceptance.getCurrency());
        head.setIeDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        if (shipmentOrders != null && !shipmentOrders.isEmpty()) {
            head.setGoodsPlace(shipmentOrders.stream()
                .map(ShipmentOrder::getPortOfLoading)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .reduce((a, b) -> a + "/" + b)
                .orElse(null));
        }
        BigDecimal totalPack = BigDecimal.ZERO;
        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalNet = BigDecimal.ZERO;
        for (int i = 0; i < aggs.size(); i++) {
            var a = aggs.get(i);
            var s = a.first();
            var mat = s.getMaterial();
            var item = s.getMaterialBatch();
            var good = new CusDeclareGood();
            good.setCusDeclareHead(head);
            good.setRegisterNo(String.valueOf(i + 1));
            good.setGdsNo(i + 1);
            good.setGdsName(mat != null ? (StringUtils.isNotBlank(mat.getInvoiceName()) ? mat.getInvoiceName() : mat.getCode()) : null);
            good.setGdsHsCode(mat != null ? mat.getHsCode() : null);
            good.setDeclQty(a.shipQty().compareTo(BigDecimal.ZERO) > 0 ? a.shipQty() : null);
            good.setDeclUnit(mat != null ? (StringUtils.isNotBlank(mat.getCustomsUnit()) ? mat.getCustomsUnit() : mat.getBaseUnit()) : null);
            good.setDeclCurr(customsAcceptance.getCurrency());
            good.setDeclPrice(item != null ? item.getContractUnitPrice() : null);
            good.setDeclPriceTotal(s.getTotalAmount());
            BigDecimal declUnitPrice = null;
            if (a.shipQty().compareTo(BigDecimal.ZERO) > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                declUnitPrice = a.totalAmount().divide(a.shipQty(), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else if (item != null) {
                declUnitPrice = item.getContractUnitPrice();
            }
            good.setDeclPrice(declUnitPrice);
            good.setDeclPriceTotal(a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? a.totalAmount() : null);
            good.setOriginCountry(supplier != null ? supplier.getCountry() : null);
            good.setStuff(mat != null ? mat.getComposition() : null);
            good.setGdsModelDesc(mat != null ? mat.getGdsModelDesc() : null);
            good.setDestPlaceCode(mat != null ? mat.getDomesticSource() : null);
            good.setMaterialId(mat != null ? mat.getId() : null);
            head.getCusDeclareGoods().add(good);
            totalPack = totalPack.add(a.shipQty());
            totalGross = totalGross.add(a.totalGross());
            totalNet = totalNet.add(a.totalNet());
        }
        head.setPackNm(totalPack.compareTo(BigDecimal.ZERO) == 0 ? null : totalPack);
        head.setGrossWet(totalGross.compareTo(BigDecimal.ZERO) == 0 ? null : totalGross);
        head.setNetWt(totalNet.compareTo(BigDecimal.ZERO) == 0 ? null : totalNet);
        return head;
    }

    public CusDeclareHead buildCusDeclareHeadFromBulkGroup(
        CustomsAcceptance customsAcceptance,
        List<BulkShipment> group,
        List<ShipmentOrder> shipmentOrders
    ) {
        if (group == null || group.isEmpty()) {
            return new CusDeclareHead();
        }
        List<BulkExportAgg> aggs = customsAcceptanceExportAggregator.buildBulkExportAggs(group);
        var first = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var factory = first.getOutboundFactory();
        var head = new CusDeclareHead();
        head.setInvNo(first.getInvoiceNo());
        head.setTradeName(factory != null ? factory.getName() : null);
        head.setFeeCurr(customsAcceptance.getCurrency());
        head.setIeDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        head.setTransMode(first.getIncoterms());
        if (shipmentOrders != null && !shipmentOrders.isEmpty()) {
            head.setGoodsPlace(shipmentOrders.stream()
                .map(ShipmentOrder::getPortOfLoading)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .reduce((a, b) -> a + "/" + b)
                .orElse(null));
        }
        BigDecimal totalPack = BigDecimal.ZERO;
        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalNet = BigDecimal.ZERO;
        for (int i = 0; i < aggs.size(); i++) {
            var a = aggs.get(i);
            var s = a.first();
            var style = s.getStyle();
            var order = s.getBulkOrder();
            var good = new CusDeclareGood();
            good.setCusDeclareHead(head);
            good.setRegisterNo(String.valueOf(i + 1));
            good.setGdsNo(i + 1);
            good.setGdsName(style != null ? (StringUtils.isNotBlank(style.getStyleDescription()) ? style.getStyleDescription() : style.getStyleName()) : null);
            good.setGdsHsCode(style != null ? style.getHsCode() : null);
            good.setGdsModelDesc(style != null ? style.getGdsModelDesc() : null);
            good.setDestPlaceCode(style != null ? style.getDomesticSource() : null);
            good.setDeclQty(a.shipQty() > 0 ? BigDecimal.valueOf(a.shipQty()) : null);
            good.setDeclUnit(style != null ? (StringUtils.isNotBlank(style.getCustomsUnit()) ? style.getCustomsUnit() : style.getGarmentUnit()) : null);
            good.setDeclCurr(customsAcceptance.getCurrency());
            BigDecimal declUnitPrice = null;
            if (a.shipQty() > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                declUnitPrice = a.totalAmount().divide(BigDecimal.valueOf(a.shipQty()), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else if (order != null) {
                declUnitPrice = order.getUnitPrice();
            }
            good.setDeclPrice(declUnitPrice);
            good.setDeclPriceTotal(a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? a.totalAmount() : null);
            good.setOriginCountry(factory != null ? factory.getCountry() : null);
            good.setStyleId(style != null ? style.getId() : null);
            head.getCusDeclareGoods().add(good);
            if (a.shipQty() > 0) totalPack = totalPack.add(BigDecimal.valueOf(a.shipQty()));
            totalGross = totalGross.add(a.totalGross());
            totalNet = totalNet.add(a.totalNet());
        }
        head.setPackNm(totalPack.compareTo(BigDecimal.ZERO) == 0 ? null : totalPack);
        head.setGrossWet(totalGross.compareTo(BigDecimal.ZERO) == 0 ? null : totalGross);
        head.setNetWt(totalNet.compareTo(BigDecimal.ZERO) == 0 ? null : totalNet);
        return head;
    }
}
