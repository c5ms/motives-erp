package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseShipmentDto;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.purchase.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseShipmentService {

    private final PurchaseShipmentRepository purchaseShipmentRepository;
    private final PurchaseContractRepository purchaseContractRepository;
    private final PurchaseContractItemRepository purchaseContractItemRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierMaterialRepository supplierMaterialRepository;

    @Transactional(readOnly = true)
    public List<PurchaseShipment> listByContractId(Long contractId) {
        return purchaseShipmentRepository.findByContractId(contractId);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseShipment save(PurchaseShipmentDto dto) {
        var shipment = Optional.ofNullable(dto.getId())
            .map(purchaseShipmentRepository::require)
            .orElseGet(PurchaseShipment::new);

        // 设置合同
        var contract = purchaseContractRepository.require(dto.getPurchaseContractId());
        shipment.setPurchaseContract(contract);

        // 新建时生成编号
        if (shipment.isNew() && shipment.getNo() == null) {
            shipment.setNo(ServiceUtils.nextNo(NoType.PURCHASE_DELIVERY));
        }

        // 设置目的地类型
        if (dto.getDestinationType() != null) {
            shipment.setDestinationType(PurchaseShipmentDestination.valueOf(dto.getDestinationType()));
        } else {
            shipment.setDestinationType(PurchaseShipmentDestination.FACTORY);
        }

        // 设置工厂
        if (dto.getFactoryId() != null) {
            var factory = factoryRepository.require(dto.getFactoryId());
            shipment.setFactory(factory);
        }

        // 设置基本信息
        shipment.setConsignee(dto.getConsignee());
        shipment.setShipmentDate(dto.getShipmentDate());
        shipment.setAddress(dto.getAddress());
        shipment.setTel(dto.getTel());
        shipment.setContact(dto.getContact());
        shipment.setRemark(dto.getRemark());

        // 设置交付进度
        if (dto.getProgress() != null) {
            shipment.setProgress(PurchaseShipmentProgress.valueOf(dto.getProgress()));
        } else if (shipment.isNew()) {
            shipment.setProgress(PurchaseShipmentProgress.NOT_SENT);
        }

        // 处理明细项
        if (dto.getItems() != null) {
            // 清除旧的明细项
            shipment.getItems().clear();

            // 添加新的明细项
            for (var itemDto : dto.getItems()) {
                var item = Optional.ofNullable(itemDto.getId())
                    .flatMap(id -> shipment.getItems().stream()
                        .filter(i -> Objects.equals(i.getId(), id))
                        .findFirst())
                    .orElseGet(PurchaseShipmentItem::new);

                // 设置合同项
                if (itemDto.getPurchaseContractItemId() != null) {
                    var contractItem = purchaseContractItemRepository.require(itemDto.getPurchaseContractItemId());
                    // 验证合同项属于当前合同
                    if (!Objects.equals(contractItem.getPurchaseContract().getId(), contract.getId())) {
                        throw new IllegalArgumentException("合同项必须属于指定的合同");
                    }
                    item.setPurchaseContractItem(contractItem);
                }

                item.setPurchaseShipment(shipment);
                
                // 设置供应商物料
                if (itemDto.getSupplierMaterialId() != null) {
                    var supplierMaterial = supplierMaterialRepository.findById(itemDto.getSupplierMaterialId()).orElse(null);
                    item.setSupplierMaterial(supplierMaterial);
                }

                // 设置数量
                if (itemDto.getQty() != null) {
                    item.setQty(itemDto.getQty());
                } else {
                    item.setQty(BigDecimal.ZERO);
                }

                item.setRemark(itemDto.getRemark());

                if (item.isNew()) {
                    shipment.getItems().add(item);
                }
            }
        }

        return purchaseShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var shipment = purchaseShipmentRepository.require(id);
        purchaseShipmentRepository.delete(shipment);
    }
}

