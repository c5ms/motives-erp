package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class DeliveryBookingExportAggregator {

    public RequestHeaderAgg aggregateRequestHeader(List<DeliveryRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return new RequestHeaderAgg(null, null, null);
        }
        String shipFrom = requests.stream()
            .map(DeliveryRequest::getPortOfLoading)
            .filter(s -> s != null && !s.isBlank())
            .distinct()
            .sorted()
            .reduce((a, b) -> a + "/" + b)
            .orElse(null);
        String destination = requests.stream()
            .map(DeliveryRequest::getPortOfDestination)
            .filter(s -> s != null && !s.isBlank())
            .distinct()
            .sorted()
            .reduce((a, b) -> a + "/" + b)
            .orElse(null);
        String transportMode = requests.stream()
            .map(DeliveryRequest::getTransportType)
            .filter(Objects::nonNull)
            .map(Enum::name)
            .distinct()
            .sorted()
            .reduce((a, b) -> a + "/" + b)
            .orElse(null);
        return new RequestHeaderAgg(shipFrom, destination, transportMode);
    }

    public List<MaterialExportAgg> buildMaterialExportAggs(List<MaterialPurchaseShipment> group) {
        if (group == null || group.isEmpty()) {
            return List.of();
        }
        boolean anyItemNo = group.stream().anyMatch(s -> s.getItemNo() != null);
        List<MaterialPurchaseShipment> sorted = new ArrayList<>(group);
        if (anyItemNo) {
            sorted.sort(Comparator
                .comparing((MaterialPurchaseShipment s) -> s.getItemNo() != null ? 0 : 1)
                .thenComparing(MaterialPurchaseShipment::getItemNo, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(s -> s.getId() != null ? s.getId() : 0L));
        }
        List<MaterialExportAgg> aggs = new ArrayList<>();
        MaterialExportAgg current = null;
        for (MaterialPurchaseShipment s : sorted) {
            if (!anyItemNo || s.getItemNo() == null) {
                if (current != null) {
                    aggs.add(current);
                    current = null;
                }
                aggs.add(MaterialExportAgg.from(s));
                continue;
            }
            if (current == null) {
                current = MaterialExportAgg.from(s);
            } else if (Objects.equals(current.itemNo(), s.getItemNo())) {
                current = current.merge(s);
            } else {
                aggs.add(current);
                current = MaterialExportAgg.from(s);
            }
        }
        if (current != null) {
            aggs.add(current);
        }
        return aggs;
    }

    public List<BulkExportAgg> buildBulkExportAggs(List<BulkShipment> group) {
        if (group == null || group.isEmpty()) {
            return List.of();
        }
        boolean anyItemNo = group.stream().anyMatch(s -> s.getItemNo() != null);
        List<BulkShipment> sorted = new ArrayList<>(group);
        if (anyItemNo) {
            sorted.sort(Comparator
                .comparing((BulkShipment s) -> s.getItemNo() != null ? 0 : 1)
                .thenComparing(BulkShipment::getItemNo, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(s -> s.getId() != null ? s.getId() : 0L));
        }
        List<BulkExportAgg> aggs = new ArrayList<>();
        BulkExportAgg current = null;
        for (BulkShipment s : sorted) {
            if (!anyItemNo || s.getItemNo() == null) {
                if (current != null) {
                    aggs.add(current);
                    current = null;
                }
                aggs.add(BulkExportAgg.from(s));
                continue;
            }
            if (current == null) {
                current = BulkExportAgg.from(s);
            } else if (Objects.equals(current.itemNo(), s.getItemNo())) {
                current = current.merge(s);
            } else {
                aggs.add(current);
                current = BulkExportAgg.from(s);
            }
        }
        if (current != null) {
            aggs.add(current);
        }
        return aggs;
    }
}
