package com.motiveschina.erp.application.listener;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetail;
import com.motiveschina.erp.domain.purchase.event.MaterialPurchaseContractSubmittedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseOrderListener {

    private final SupplierMaterialRepository supplierMaterialRepository;

    @EventListener
    @Transactional
    public void on(MaterialPurchaseContractSubmittedEvent event) {
        var purchaseOrder = event.getPurchaseOrder();
        var deliveryDate = purchaseOrder.getDeliveryDate() != null ? purchaseOrder.getDeliveryDate() : LocalDate.now();
        var currency = purchaseOrder.getCurrency();

        var detailMap = purchaseOrder.getItems().stream()
            .flatMap(item -> item.getDetails().stream())
            .filter(detail -> detail.getSupplierMaterial() != null && detail.getPrice() != null)
            .collect(Collectors.groupingBy(
                MaterialPurchaseDetail::getSupplierMaterial,
                Collectors.maxBy(Comparator.comparing(MaterialPurchaseDetail::getPrice))
            ));

        for (Map.Entry<SupplierMaterial, java.util.Optional<MaterialPurchaseDetail>> entry : detailMap.entrySet()) {
            var supplierMaterial = entry.getKey();
            var maxPriceDetail = entry.getValue().orElse(null);
            if (maxPriceDetail != null && maxPriceDetail.getPrice() != null) {
                supplierMaterial.registerPrice(currency, maxPriceDetail.getPrice(), deliveryDate);
                supplierMaterialRepository.save(supplierMaterial);
            }
        }
    }

}
