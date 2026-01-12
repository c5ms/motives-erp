package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.vo.MaterialScheduleVo;
import com.motiveschina.erp.application.model.vo.PurchaseContractVo;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.purchase.PurchaseContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialScheduleConverter {

    private final MaterialScheduleRepository materialScheduleRepository;
    private final PurchaseContractRepository purchaseContractRepository;

    public Optional<MaterialScheduleDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialScheduleRepository.findById(id).map(this::toDto);
    }

    public MaterialScheduleDto toDto(MaterialSchedule schedule) {
        if (schedule == null) {
            return null;
        }
        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var materialPreparationConverter = SpringUtil.getBean(MaterialPreparationConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var contract = schedule.getContractId() != null
            ? purchaseContractRepository.findById(schedule.getContractId())
                .map(c -> PurchaseContractVo.builder()
                    .id(c.getId())
                    .no(c.getNo())
                    .status(c.getStatus())
                    .totalAmountWithTax(c.getAmount() != null ? c.getAmount().getTotalAmountWithTax() : null)
                    .build())
                .orElse(null)
            : null;
        return MaterialScheduleDto.builder()
            .id(schedule.getId())
            .planId(schedule.getPlan() != null ? schedule.getPlan().getId() : null)
            .bulkOrderId(schedule.getBulkOrderId())
            .supplierId(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null).orElse(null))
            .material(materialConverter.toVo(schedule.getMaterial() != null ? schedule.getMaterial().getId() : null).orElse(null))
            .bulkOrder(bulkOrderConverter.toVo(schedule.getBulkOrderId()).orElse(null))
            .preparation(schedule.getPlan() != null && schedule.getPlan().getPreparationId() != null
                ? materialPreparationConverter.toVo(schedule.getPlan().getPreparationId()).orElse(null)
                : null)
            .customer(customerConverter.toVo(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null).orElse(null))
            .scheduleQty(schedule.getScheduleQty())
            .effectiveQty(schedule.getEffectiveQty())
            .unitPrice(schedule.getUnitPrice())
            .deliveryDate(schedule.getDeliveryDate())
            .currency(schedule.getCurrency())
            .totalAmount(schedule.getTotalAmount())
            .contractId(schedule.getContractId())
            .contract(contract)
            .status(schedule.getStatus())
            .remark(schedule.getRemark())
            .purpose(schedule.getPurpose())
            .materialColor(schedule.getMaterialColor())
            .materialSize(schedule.getMaterialSize())
            .receiveFactoryId(schedule.getReceiveFactory() != null ? schedule.getReceiveFactory().getId() : null)
            .receiveFactory(schedule.getReceiveFactory() != null ? factoryConverter.toVo(schedule.getReceiveFactory().getId()).orElse(null) : null)
            .isOverflow(schedule.isOverflow())
            .build();
    }

    public Optional<MaterialScheduleVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialScheduleRepository.findById(id).map(this::toVo);
    }

    public MaterialScheduleVo toVo(MaterialSchedule schedule) {
        if (schedule == null) {
            return null;
        }
        var contract = schedule.getContractId() != null
            ? purchaseContractRepository.findById(schedule.getContractId())
                .map(c -> PurchaseContractVo.builder()
                    .id(c.getId())
                    .no(c.getNo())
                    .status(c.getStatus())
                    .totalAmountWithTax(c.getAmount() != null ? c.getAmount().getTotalAmountWithTax() : null)
                    .build())
                .orElse(null)
            : null;
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return MaterialScheduleVo.builder()
            .id(schedule.getId())
            .planId(schedule.getPlan() != null ? schedule.getPlan().getId() : null)
            .bulkOrderId(schedule.getBulkOrderId())
            .supplierId(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null)
            .customer(customerConverter.toVo(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null).orElse(null))
            .scheduleQty(schedule.getScheduleQty())
            .effectiveQty(schedule.getEffectiveQty())
            .deliveryDate(schedule.getDeliveryDate())
            .currency(schedule.getCurrency())
            .unitPrice(schedule.getUnitPrice())
            .totalAmount(schedule.getTotalAmount())
            .contractId(schedule.getContractId())
            .contract(contract)
            .status(schedule.getStatus())
            .purpose(schedule.getPurpose())
            .materialColor(schedule.getMaterialColor())
            .materialSize(schedule.getMaterialSize())
            .remark(schedule.getRemark())
            .isOverflow(schedule.isOverflow())
            .build();
    }

}
