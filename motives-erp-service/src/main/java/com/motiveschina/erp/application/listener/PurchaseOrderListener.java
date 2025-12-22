package com.motiveschina.erp.application.listener;

import com.motiveschina.erp.domain.purchase.MaterialPurchaseHistory;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseHistoryRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetail;
import com.motiveschina.erp.domain.purchase.event.MaterialPurchaseContractRevokedEvent;
import com.motiveschina.erp.domain.purchase.event.MaterialPurchaseContractSubmittedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseOrderListener {

    private final SupplierMaterialRepository supplierMaterialRepository;
    private final MaterialPurchaseHistoryRepository materialPurchaseHistoryRepository;

    @EventListener
    @Transactional
    public void on(MaterialPurchaseContractSubmittedEvent event) {
        var purchaseOrder = event.getPurchaseOrder();
        var deliveryDate = purchaseOrder.getDeliveryDate() != null ? purchaseOrder.getDeliveryDate() : LocalDate.now();
        var currency = purchaseOrder.getCurrency();
        var contract = purchaseOrder.getMaterialPurchaseContract();

        var detailMap = purchaseOrder.getItems().stream()
            .flatMap(item -> item.getDetails().stream())
            .filter(detail -> detail.getSupplierMaterial() != null && detail.getPrice() != null)
            .collect(Collectors.groupingBy(
                MaterialPurchaseDetail::getSupplierMaterial,
                Collectors.maxBy(Comparator.comparing(MaterialPurchaseDetail::getPrice))
            ));

        for (var item : purchaseOrder.getItems()) {
            for (var detail : item.getDetails()) {
                if (detail.getSupplierMaterial() != null && detail.getMaterial() != null && detail.getPrice() != null) {
                    var history = new MaterialPurchaseHistory();
                    history.setMaterial(detail.getMaterial());
                    history.setSupplier(purchaseOrder.getSupplier());
                    history.setSupplierMaterial(detail.getSupplierMaterial());
                    history.setQuantity(detail.getQuantity() != null ? detail.getQuantity() : BigDecimal.ZERO);
                    history.setUnitPrice(detail.getPrice());
                    history.setCurrency(currency);
                    if (contract != null) {
                        history.setContractNo(contract.getNo());
                        history.setCustomContractNo(contract.getCustomContractNo());
                    }
                    history.setPurchaseDate(deliveryDate);
                    materialPurchaseHistoryRepository.save(history);
                }
            }
        }

        for (Map.Entry<SupplierMaterial, java.util.Optional<MaterialPurchaseDetail>> entry : detailMap.entrySet()) {
            var supplierMaterial = entry.getKey();
            var maxPriceDetail = entry.getValue().orElse(null);
            if (maxPriceDetail != null && maxPriceDetail.getPrice() != null) {
                supplierMaterial.registerPrice(currency, maxPriceDetail.getPrice(), deliveryDate);
                supplierMaterialRepository.save(supplierMaterial);
            }
        }
    }

    @EventListener
    @Transactional
    public void on(MaterialPurchaseContractRevokedEvent event) {
        var purchaseOrder = event.getPurchaseOrder();
        var contract = purchaseOrder.getMaterialPurchaseContract();
        if (contract != null) {
            var supplierMaterials = purchaseOrder.getItems().stream()
                .flatMap(item -> item.getDetails().stream())
                .map(MaterialPurchaseDetail::getSupplierMaterial)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

            for (var supplierMaterial : supplierMaterials) {
                materialPurchaseHistoryRepository.deleteBySupplierMaterialIdAndContractNo(supplierMaterial.getId(), contract.getNo());

                var latestHistory = materialPurchaseHistoryRepository.findTop1BySupplierMaterialIdOrderByPurchaseDateDesc(supplierMaterial.getId())
                    .stream()
                    .findFirst();

                if (latestHistory.isPresent()) {
                    var history = latestHistory.get();
                    supplierMaterial.registerPrice(history.getCurrency(), history.getUnitPrice(), history.getPurchaseDate());
                } else {
                    supplierMaterial.setLatestPrice(null);
                }
                supplierMaterialRepository.save(supplierMaterial);
            }
        }
    }

}
