package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.converter.SupplierMaterialConverter;
import com.motiveschina.erp.application.model.dto.PurchaseContractSummaryDto;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.plan.materialv2.MaterialSchedule;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleItem;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleRepository;
import com.motiveschina.erp.domain.purchasev2.PurchaseContract;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractItem;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MaterialScheduleItemAggregator {

    public static final String DICTIONARY_MATERIAL_UNIT = "MaterialUnit";
    public static final String DICTIONARY_CURRENCY = "Currency";
    public static final String DICTIONARY_PAYMENT_METHOD = "PaymentMethod";
    public static final String DICTIONARY_FEE_TYPE = "FeeType";

    public List<PurchaseContractSummaryDto> aggregateItems(PurchaseContract contract) {
        if (contract == null || CollectionUtils.isEmpty(contract.getItems())) {
            return Collections.emptyList();
        }

        var scheduleIds = contract.getItems().stream()
            .map(PurchaseContractItem::getScheduleId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(scheduleIds)) {
            return Collections.emptyList();
        }
        var materialScheduleRepository = SpringUtil.getBean(MaterialScheduleRepository.class);

        var schedules = materialScheduleRepository.findAllById(scheduleIds).stream()
            .filter(schedule -> CollectionUtils.isNotEmpty(schedule.getItems()))
            .toList();

        if (CollectionUtils.isEmpty(schedules)) {
            return Collections.emptyList();
        }

        Map<String, PurchaseContractSummaryDto> groupedMap = new LinkedHashMap<>();

        schedules.stream()
            .flatMap(schedule -> schedule.getItems().stream()
                .filter(this::isValidItem)
                .map(item -> new ScheduleItemContext(schedule, item)))
            .forEach(context -> processItem(context, groupedMap));

        return new ArrayList<>(groupedMap.values());
    }

    private boolean isValidItem(MaterialScheduleItem item) {
        return item.getSupplierMaterial() != null
            && item.getSupplierMaterial().getId() != null
            && item.getUnitPrice() != null;
    }

    private void processItem(ScheduleItemContext context, Map<String, PurchaseContractSummaryDto> groupedMap) {
        String key = buildGroupKey(context.item);
        groupedMap.compute(key, (k, existing) -> {
            if (existing != null) {
                return mergeItem(existing, context.item);
            } else {
                return createSummary(context);
            }
        });
    }

    private String buildGroupKey(MaterialScheduleItem item) {
        return String.valueOf(item.getSupplierMaterial().getId());
    }

    private PurchaseContractSummaryDto mergeItem(PurchaseContractSummaryDto existing, MaterialScheduleItem item) {
        BigDecimal existingQty = Optional.ofNullable(existing.getQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal newQty = Optional.ofNullable(item.getQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal totalQty = existingQty.add(newQty);

        BigDecimal existingPrice = Optional.ofNullable(existing.getPrice()).orElse(BigDecimal.ZERO);
        BigDecimal newPrice = Optional.ofNullable(item.getUnitPrice()).orElse(BigDecimal.ZERO);
        BigDecimal existingAmount = existingQty.multiply(existingPrice);
        BigDecimal newAmount = newQty.multiply(newPrice);
        BigDecimal totalAmount = existingAmount.add(newAmount);
        BigDecimal weightedAveragePrice = totalQty.compareTo(BigDecimal.ZERO) > 0
            ? totalAmount.divide(totalQty, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        var merged = new PurchaseContractSummaryDto();
        merged.setSupplierMaterialId(existing.getSupplierMaterialId());
        merged.setSupplierMaterial(existing.getSupplierMaterial());
        merged.setPrice(weightedAveragePrice);
        merged.setQuantity(totalQty);
        merged.setUnitLabel(existing.getUnitLabel());
        return merged;
    }

    private PurchaseContractSummaryDto createSummary(ScheduleItemContext context) {
        var supplierMaterial = context.item.getSupplierMaterial();
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);

        var summary = new PurchaseContractSummaryDto();
        summary.setSupplierMaterialId(supplierMaterial != null ? supplierMaterial.getId() : null);
        summary.setSupplierMaterial(supplierMaterial != null ? supplierMaterialConverter.toVo(supplierMaterial) : null);
        summary.setPrice(context.item.getUnitPrice());
        summary.setQuantity(Optional.ofNullable(context.item.getQuantity()).orElse(BigDecimal.ZERO));
        String unit = supplierMaterial != null ? supplierMaterial.getUnit() : null;
        summary.setUnitLabel(getDictLabel(DICTIONARY_MATERIAL_UNIT, unit));
        return summary;
    }

    public String getDictLabel(String dictionary, String code) {
        if (StringUtils.isBlank(code)) {
            return "-";
        }

        try {
            var bizDictRepository = SpringUtil.getBean(BizDictRepository.class);
            return bizDictRepository.findByDictionaryAndCode(dictionary, code)
                .filter(bizDict -> bizDict.getStatus() == BizDictStatus.ENABLED)
                .map(bizDict -> StringUtils.isNotBlank(bizDict.getLabel()) ? bizDict.getLabel() : code)
                .orElse(code);
        } catch (Exception e) {
            return code;
        }
    }

    private static class ScheduleItemContext {
        final MaterialSchedule schedule;
        final MaterialScheduleItem item;

        ScheduleItemContext(MaterialSchedule schedule, MaterialScheduleItem item) {
            this.schedule = schedule;
            this.item = item;
        }
    }
}
