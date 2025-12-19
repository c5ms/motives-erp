package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetail;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * 物料采购明细聚合工具类
 * 用于在 Thymeleaf 模板中整合相同的采购明细数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPurchaseDetailAggregator {

    private static final String DICTIONARY_MATERIAL_UNIT = "MaterialUnit";

    private final BizDictRepository bizDictRepository;

    /**
     * 聚合后的明细数据
     */
    @Getter
    @Builder
    public static class AggregatedDetail {
        private SupplierMaterial supplierMaterial;
        private BigDecimal price;
        private BigDecimal quantity;
        private LocalDate deliveryDate;
        private String unitLabel;
    }

    /**
     * 从采购单中聚合所有明细数据
     * 按 supplierMaterial.id + price 分组，数量累加
     *
     * @param order 采购单
     * @return 聚合后的明细列表
     */
    public List<AggregatedDetail> aggregateDetails(MaterialPurchaseOrder order) {
        if (order == null || CollectionUtils.isEmpty(order.getItems())) {
            return Collections.emptyList();
        }

        Map<String, AggregatedDetail> groupedMap = new LinkedHashMap<>();

        order.getItems().stream()
            .filter(item -> CollectionUtils.isNotEmpty(item.getDetails()))
            .flatMap(item -> item.getDetails().stream())
            .filter(this::isValidDetail)
            .forEach(detail -> processDetail(detail, order, groupedMap));

        return new ArrayList<>(groupedMap.values());
    }

    private boolean isValidDetail(MaterialPurchaseDetail detail) {
        return detail.getSupplierMaterial() != null
            && detail.getSupplierMaterial().getId() != null
            && detail.getPrice() != null;
    }

    private void processDetail(MaterialPurchaseDetail detail, MaterialPurchaseOrder order, Map<String, AggregatedDetail> groupedMap) {
        String key = buildGroupKey(detail);
        groupedMap.compute(key, (k, existing) -> {
            if (existing != null) {
                return mergeDetail(existing, detail);
            } else {
                return createAggregatedDetail(detail, order);
            }
        });
    }

    private String buildGroupKey(MaterialPurchaseDetail detail) {
        return detail.getSupplierMaterial().getId() + "_" + detail.getPrice();
    }

    private AggregatedDetail mergeDetail(AggregatedDetail existing, MaterialPurchaseDetail detail) {
        BigDecimal existingQty = Optional.ofNullable(existing.getQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal newQty = Optional.ofNullable(detail.getQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal totalQty = existingQty.add(newQty);

        return AggregatedDetail.builder()
            .supplierMaterial(existing.getSupplierMaterial())
            .price(existing.getPrice())
            .quantity(totalQty)
            .deliveryDate(existing.getDeliveryDate())
            .unitLabel(existing.getUnitLabel())
            .build();
    }

    private AggregatedDetail createAggregatedDetail(MaterialPurchaseDetail detail, MaterialPurchaseOrder order) {
        SupplierMaterial supplierMaterial = detail.getSupplierMaterial();
        String unit = supplierMaterial != null ? supplierMaterial.getUnit() : null;
        String unitLabel = getUnitLabel(unit);

        return AggregatedDetail.builder()
            .supplierMaterial(supplierMaterial)
            .price(detail.getPrice())
            .quantity(Optional.ofNullable(detail.getQuantity()).orElse(BigDecimal.ZERO))
            .deliveryDate(order.getDeliveryDate())
            .unitLabel(unitLabel)
            .build();
    }

    /**
     * 获取物料单位的显示文本
     * 通过 MaterialUnit 字典将单位代码转换为显示文本
     *
     * @param unit 单位代码
     * @return 单位显示文本，如果 unit 为空或找不到对应的字典项，返回 "-" 或原始值
     */
    private String getUnitLabel(String unit) {
        if (StringUtils.isBlank(unit)) {
            return "-";
        }

        try {
            return bizDictRepository.findByDictionaryAndCode(DICTIONARY_MATERIAL_UNIT, unit)
                .filter(bizDict -> bizDict.getStatus() == BizDictStatus.ENABLED)
                .map(bizDict -> StringUtils.isNotBlank(bizDict.getLabel()) ? bizDict.getLabel() : unit)
                .orElse(unit);
        } catch (Exception e) {
            log.warn("获取物料单位字典失败，单位代码: {}", unit, e);
            return unit;
        }
    }
}
