package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.customs.export.CusExpRequest;
import com.motiveschina.erp.domain.customs.export.CusExpRequestGood;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CustomsManager {

    private final BulkShipmentRepository bulkShipmentRepository;


    public void updateBulkShipmentsByCusExpRequests (List<CusExpRequest> requests, Long decId){
        var bulkShipmentIds = requests.stream()
            .flatMap(request -> request.getGoods().stream()).map(CusExpRequestGood::getBulkShipmentId)
            .toList();
        var bulkShipments = bulkShipmentRepository.findAllById(bulkShipmentIds);
        bulkShipments.forEach(bulkShipment -> bulkShipment.setCusExpDecId(decId));
        bulkShipmentRepository.saveAll(bulkShipments);
    }

    public void updateBulkShipmentsByCusExpDecId (Long cusExpDecId){
        var bulkShipments = bulkShipmentRepository.findByCusExpDecId(cusExpDecId);
        bulkShipments.forEach(bulkShipment -> bulkShipment.setCusExpDecId(null));
        bulkShipmentRepository.saveAll(bulkShipments);
    }
}
