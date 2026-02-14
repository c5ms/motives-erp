package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseVo;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseConverter {

    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;

    public Optional<MaterialPurchaseDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseDto toDto(MaterialPurchase schedule) {
        if (schedule == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var materialPreparationConverter = SpringUtil.getBean(MaterialPrepOrderConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var contract = schedule.getContractId() != null
            ? materialPurchaseContractRepository.findById(schedule.getContractId())
            .map(c -> MaterialPurchaseContractVo.builder()
                .id(c.getId())
                .no(c.getNo())
                .status(c.getStatus())
                .totalAmountWithTax(c.getAmount().getTotalAmountWithTax())
                .build())
            .orElse(null)
            : null;
        return MaterialPurchaseDto.builder()
            .id(schedule.getId())
            .requestId(schedule.getRequest() != null ? schedule.getRequest().getId() : null)
            .bulkOrderId(schedule.getBulkOrderId())
            .supplierId(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null).orElse(null))
            .materialId(schedule.getMaterial() != null ? schedule.getMaterial().getId() : null)
            .materialPriceId(schedule.getMaterialPrice() != null ? schedule.getMaterialPrice().getId() : null)
            .material(materialConverter.toVo(schedule.getMaterial() != null ? schedule.getMaterial().getId() : null).orElse(null))
            .bulkOrder(bulkOrderConverter.toVo(schedule.getBulkOrderId()).orElse(null))
            .preparation(schedule.getRequest() != null && schedule.getRequest().getPreparationId() != null
                ? materialPreparationConverter.toVo(schedule.getRequest().getPreparationId()).orElse(null)
                : null)
            .customer(customerConverter.toVo(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null).orElse(null))
            .scheduleQty(schedule.getScheduleQty())
            .effectiveQty(schedule.getEffectiveQty())
            .receivedQty(schedule.getReceivedQty())
            .returnedQty(schedule.getId() != null ? materialPurchaseReturnRepository.sumReturnedQty(schedule.getId(), MaterialPurchaseReturnStatus.EFFECTIVE) : null)
            .isReceived(schedule.isReceived())
            .unitPrice(schedule.getUnitPrice())
            .deliveryDate(schedule.getDeliveryDate())
            .currency(schedule.getCurrency())
            .totalAmount(schedule.getTotalAmount())
            .contractId(schedule.getContractId())
            .contract(contract)
            .status(schedule.getStatus())
            .remark(schedule.getRemark())
            .purpose(schedule.getPurpose())
            .receiveFactoryId(schedule.getReceiveFactory() != null ? schedule.getReceiveFactory().getId() : null)
            .receiveFactory(schedule.getReceiveFactory() != null ? factoryConverter.toVo(schedule.getReceiveFactory().getId()).orElse(null) : null)
            .build();
    }

    public Optional<MaterialPurchaseVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseVo toVo(MaterialPurchase schedule) {
        if (schedule == null) {
            return null;
        }
        var contract = schedule.getContractId() != null
            ? materialPurchaseContractRepository.findById(schedule.getContractId())
            .map(c -> MaterialPurchaseContractVo.builder()
                .id(c.getId())
                .no(c.getNo())
                .status(c.getStatus())
                .totalAmountWithTax(c.getAmount().getTotalAmountWithTax())
                .build())
            .orElse(null)
            : null;
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return MaterialPurchaseVo.builder()
            .id(schedule.getId())
            .planId(schedule.getRequest() != null ? schedule.getRequest().getId() : null)
            .bulkOrderId(schedule.getBulkOrderId())
            .supplierId(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null)
            .scheduleQty(schedule.getScheduleQty())
            .effectiveQty(schedule.getEffectiveQty())
            .receivedQty(schedule.getReceivedQty())
            .returnedQty(schedule.getId() != null ? materialPurchaseReturnRepository.sumReturnedQty(schedule.getId(), MaterialPurchaseReturnStatus.EFFECTIVE) : null)
            .deliveryDate(schedule.getDeliveryDate())
            .currency(schedule.getCurrency())
            .unitPrice(schedule.getUnitPrice())
            .totalAmount(schedule.getTotalAmount())
            .contractId(schedule.getContractId())
            .status(schedule.getStatus())
            .purpose(schedule.getPurpose())
            .remark(schedule.getRemark())
            .build();
    }

}
