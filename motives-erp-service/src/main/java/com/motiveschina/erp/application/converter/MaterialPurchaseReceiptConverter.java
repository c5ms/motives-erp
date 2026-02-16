package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseReceiptVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseReceiptConverter {

    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final SupplierRepository supplierRepository;
    private final MaterialRepository materialRepository;
    private final FactoryRepository factoryRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final ModelMapper modelMapper;

    public Optional<MaterialPurchaseReceiptVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return materialPurchaseReceiptRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseReceiptVo toVo(MaterialPurchaseReceipt receipt) {
        if (receipt == null) return null;
        var contractNo = receipt.getContractId() != null ? materialPurchaseContractRepository.findById(receipt.getContractId()).map(c -> c.getNo() != null ? c.getNo().toString() : null).orElse(null) : null;
        return MaterialPurchaseReceiptVo.builder()
            .id(receipt.getId())
            .no(receipt.getNo())
            .receiveDate(receipt.getReceiveDate())
            .status(receipt.getStatus())
            .contractNo(contractNo)
            .build();
    }

    public MaterialPurchaseReceiptDto toDto(MaterialPurchaseReceipt receipt) {
        if (receipt == null) return null;
        var supplierId = receipt.getSupplier() != null ? receipt.getSupplier().getId() : null;
        var contractVo = receipt.getContractId() != null ? materialPurchaseContractRepository.findById(receipt.getContractId())
            .map(c -> MaterialPurchaseContractVo.builder().id(c.getId()).no(c.getNo()).status(c.getStatus()).totalAmountWithTax(c.getAmount().getTotalAmountWithTax()).build()).orElse(null) : null;
        return new MaterialPurchaseReceiptDto()
            .setId(receipt.getId())
            .setVersion(receipt.getVersion())
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setMaterialCategory(receipt.getMaterialCategory())
            .setNo(receipt.getNo())
            .setReceiveDate(receipt.getReceiveDate())
            .setReceiver(receipt.getReceiver())
            .setRemark(receipt.getRemark())
            .setContractId(receipt.getContractId())
            .setContractNo(contractVo != null && contractVo.getNo() != null ? contractVo.getNo().toString() : null)
            .setContract(contractVo)
            .setStatus(receipt.getStatus())
            .setItems(toItemDtos(receipt.getItems()))
            .setCreateAt(receipt.getCreateAt())
            .setUpdateAt(receipt.getUpdateAt());
    }

    private List<MaterialPurchaseReceiptItemDto> toItemDtos(List<MaterialPurchaseReceiptItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialPurchaseReceiptItemDto toItemDto(MaterialPurchaseReceiptItem item) {
        if (item == null) return null;
        var materialId = item.getMaterial() != null ? item.getMaterial().getId() : null;
        var supplierId = item.getSupplier() != null ? item.getSupplier().getId() : null;
        var receiveFactoryId = item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null;
        return new MaterialPurchaseReceiptItemDto()
            .setId(item.getId())
            .setVersion(item.getVersion())
            .setPurchaseId(item.getPurchaseId())
            .setMaterialId(materialId)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setReceiveFactoryId(receiveFactoryId)
            .setReceiveFactory(Optional.ofNullable(receiveFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setReceiveQty(item.getReceiveQty())
            .setReturnedQty(item.getReturnedQty())
            .setBulkOrderId(item.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setBulkMaterialId(item.getBulkMaterialId())
            .setRemark(item.getRemark())
            .setIsFinal(item.isFinal())
            .setPurchase(Optional.ofNullable(item.getPurchaseId()).flatMap(materialPurchaseRepository::findById).map(p -> modelMapper.map(p, MaterialPurchaseVo.class)).orElse(null));
    }
}
