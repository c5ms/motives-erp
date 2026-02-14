package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseReceiptVo;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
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
public class MaterialPurchaseReceiptConverter {

    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;

    public Optional<MaterialPurchaseReceiptDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseReceiptRepository.findById(id).map(this::toDto);
    }

    public Optional<MaterialPurchaseReceiptVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseReceiptRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseReceiptVo toVo(MaterialPurchaseReceipt receipt) {
        if (receipt == null) {
            return null;
        }
        var contractNo = receipt.getContractId() != null
            ? materialPurchaseContractRepository.findById(receipt.getContractId())
                .map(c -> c.getNo() != null ? c.getNo().toString() : null)
                .orElse(null)
            : null;
        return MaterialPurchaseReceiptVo.builder()
            .id(receipt.getId())
            .no(receipt.getNo())
            .receiveDate(receipt.getReceiveDate())
            .status(receipt.getStatus())
            .contractNo(contractNo)
            .build();
    }

    public MaterialPurchaseReceiptDto toDto(MaterialPurchaseReceipt receipt) {
        if (receipt == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var contractVo = receipt.getContractId() != null
            ? materialPurchaseContractRepository.findById(receipt.getContractId())
                .map(c -> MaterialPurchaseContractVo.builder()
                    .id(c.getId())
                    .no(c.getNo())
                    .status(c.getStatus())
                    .totalAmountWithTax(c.getAmount().getTotalAmountWithTax())
                    .build())
                .orElse(null)
            : null;
        return MaterialPurchaseReceiptDto.builder()
            .id(receipt.getId())
            .version(receipt.getVersion())
            .supplierId(receipt.getSupplier() != null ? receipt.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(receipt.getSupplier() != null ? receipt.getSupplier().getId() : null).orElse(null))
            .materialCategory(receipt.getMaterialCategory())
            .no(receipt.getNo())
            .receiveDate(receipt.getReceiveDate())
            .receiver(receipt.getReceiver())
            .remark(receipt.getRemark())
            .contractId(receipt.getContractId())
            .contractNo(contractVo != null && contractVo.getNo() != null ? contractVo.getNo().toString() : null)
            .contract(contractVo)
            .status(receipt.getStatus())
            .items(toItemDtos(receipt.getItems()))
            .createAt(receipt.getCreateAt())
            .updateAt(receipt.getUpdateAt())
            .build();
    }

    private List<MaterialPurchaseReceiptItemDto> toItemDtos(List<MaterialPurchaseReceiptItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public MaterialPurchaseReceiptItemDto toItemDto(MaterialPurchaseReceiptItem item) {
        if (item == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialScheduleConverter = SpringUtil.getBean(MaterialPurchaseConverter.class);
        return MaterialPurchaseReceiptItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseId(item.getPurchaseId())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .supplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
            .receiveFactoryId(item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null)
            .receiveFactory(item.getReceiveFactory() != null ? factoryConverter.toVo(item.getReceiveFactory().getId()).orElse(null) : null)
            .receiveQty(item.getReceiveQty())
            .returnedQty(item.getReturnedQty())
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .bulkMaterialId(item.getBulkMaterialId())
            .remark(item.getRemark())
            .isFinal(item.isFinal())
            .purchase(materialScheduleConverter.toVo(item.getPurchaseId()).orElse(null))
            .build();
    }
}
