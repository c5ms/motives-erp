package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.application.model.dto.CustomsDeclarationFileDto;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.customs.CusDeclareGood;
import com.motiveschina.erp.domain.customs.CusDeclareHead;
import com.motiveschina.erp.domain.customs.CusDeclareHeadRepository;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclaration;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclarationFile;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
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
public class CustomsDeclarationDocumentBuilder {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final CusDeclareHeadRepository cusDeclareHeadRepository;
    private final CustomsDeclarationExportAggregator customsDeclarationExportAggregator;

    public String buildMaterialGroupKey(Long declarationId, DeliveryRequest request, MaterialShipment shipment) {
        var invoiceNo = Optional.ofNullable(request.getInvoiceNo()).orElse("");
        var split = Optional.ofNullable(shipment.getSplitLabel()).orElse("");
        return declarationId + ":MATERIAL:" + invoiceNo + ":" + split;
    }

    public String buildBulkGroupKey(Long declarationId, BulkShipment shipment) {
        Long emlHeadId = shipment.getEmlHead() != null ? shipment.getEmlHead().getId() : null;
        if (emlHeadId == null) {
            return declarationId + ":BULK:";
        }
        return declarationId + ":BULK:" + emlHeadId;
    }

    public Map<String, List<MaterialShipment>> buildMaterialGroups(Long declarationId) {
        var requests = deliveryRequestRepository.findByCustomsDeclarationId(declarationId);
        var requestMap = requests.stream()
            .filter(r -> r.getId() != null)
            .collect(Collectors.toMap(DeliveryRequest::getId, Function.identity()));
        var requestIds = requestMap.keySet();
        Map<String, List<MaterialShipment>> groups = new HashMap<>();
        for (Long rid : requestIds) {
            var req = requestMap.get(rid);
            var shipments = materialShipmentRepository.findByDeliveryRequestId(rid);
            for (var s : shipments) {
                if (Boolean.TRUE.equals(s.getSupplierCustoms())) {
                    continue;
                }
                var key = buildMaterialGroupKey(declarationId, req, s);
                groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
            }
        }
        return groups;
    }

    public Map<String, List<BulkShipment>> buildBulkGroups(Long declarationId) {
        var requests = deliveryRequestRepository.findByCustomsDeclarationId(declarationId);
        var requestIds = requests.stream().map(DeliveryRequest::getId).filter(r -> r != null).toList();
        if (requestIds.isEmpty()) return new HashMap<>();
        var shipments = bulkShipmentRepository.findByDeliveryRequestIdIn(requestIds);
        Map<String, List<BulkShipment>> groups = new HashMap<>();
        for (var s : shipments) {
            var key = buildBulkGroupKey(declarationId, s);
            if (key == null) continue;
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }
        return groups;
    }

    public CustomsDeclarationFileDto buildFileDtoFromMaterialGroup(List<MaterialShipment> group) {
        if (group == null || group.isEmpty()) return null;
        var first = group.get(0);
        var request = deliveryRequestRepository.require(first.getDeliveryRequestId());
        var dto = new CustomsDeclarationFileDto();
        dto.setCustomsDeclarationId(request.getCustomsDeclarationId());
        dto.setGoodType(DeliveryGoodType.MATERIAL);
        dto.setGroupInvoiceNo(request.getInvoiceNo());
        dto.setGroupSplitLabel(first.getSplitLabel());
        dto.setGroupEmlHeadId(first.getEmlHead() != null ? first.getEmlHead().getId() : null);
        dto.setInvoiceNo(request.getInvoiceNo());
        return dto;
    }

    public CustomsDeclarationFileDto buildFileDtoFromBulkGroup(List<BulkShipment> group) {
        if (group == null || group.isEmpty()) return null;
        var first = group.get(0);
        var dto = new CustomsDeclarationFileDto();
        dto.setCustomsDeclarationId(first.getCustomsDeclarationId());
        dto.setGoodType(DeliveryGoodType.BULK);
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

    public Map<String, CustomsDeclarationFile> buildFileDocMap(List<CustomsDeclarationFile> docs) {
        Map<String, CustomsDeclarationFile> docMap = new HashMap<>();
        for (var d : docs) {
            String sourceType = d.getGoodType() != null ? d.getGoodType().name() : null;
            docMap.put(docKey(sourceType, d.getGroupInvoiceNo(), d.getGroupSplitLabel(), d.getGroupEmlHeadId()), d);
        }
        return docMap;
    }

    public CusDeclareHead buildCusDeclareHeadFromMaterialGroup(
        CustomsDeclaration declaration,
        List<MaterialShipment> group,
        List<DeliveryRequest> requests
    ) {
        if (group == null || group.isEmpty()) {
            return new CusDeclareHead();
        }
        List<MaterialExportAgg> aggs = customsDeclarationExportAggregator.buildMaterialExportAggs(group);
        var first = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var request = deliveryRequestRepository.require(first.getDeliveryRequestId());
        var supplier = first.getSupplier();
        var head = new CusDeclareHead();
        head.setInvNo(request.getInvoiceNo());
        head.setTradeName(supplier != null ? supplier.getName() : null);
        head.setFeeCurr(declaration.getCurrency());
        head.setIeDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        if (requests != null && !requests.isEmpty()) {
            head.setGoodsPlace(requests.stream()
                .map(DeliveryRequest::getPortOfLoading)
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
            good.setGdsHsCode(s.getHsCode());
            good.setDeclQty(a.shipQty().compareTo(BigDecimal.ZERO) > 0 ? a.shipQty() : null);
            good.setDeclUnit(mat != null ? mat.getBaseUnit() : null);
            good.setDeclCurr(declaration.getCurrency());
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
            good.setGdsModelDesc(mat != null ? mat.getSpecification() : null);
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
        CustomsDeclaration declaration,
        List<BulkShipment> group,
        List<DeliveryRequest> requests
    ) {
        if (group == null || group.isEmpty()) {
            return new CusDeclareHead();
        }
        List<BulkExportAgg> aggs = customsDeclarationExportAggregator.buildBulkExportAggs(group);
        var first = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var factory = first.getOutboundFactory();
        var head = new CusDeclareHead();
        head.setInvNo(first.getInvoiceNo());
        head.setTradeName(factory != null ? factory.getName() : null);
        head.setFeeCurr(declaration.getCurrency());
        head.setIeDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        head.setTransMode(first.getIncoterms());
        if (requests != null && !requests.isEmpty()) {
            head.setGoodsPlace(requests.stream()
                .map(DeliveryRequest::getPortOfLoading)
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
            good.setDeclQty(a.shipQty() > 0 ? BigDecimal.valueOf(a.shipQty()) : null);
            good.setDeclUnit(style != null ? style.getGarmentUnit() : null);
            good.setDeclCurr(declaration.getCurrency());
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