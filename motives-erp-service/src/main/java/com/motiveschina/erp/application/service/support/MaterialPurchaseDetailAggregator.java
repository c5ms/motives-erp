package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.converter.SupplierMaterialConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractSummaryDto;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetail;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseDetailAggregator {

    public static final String DICTIONARY_MATERIAL_UNIT = "MaterialUnit";
    public static final String DICTIONARY_CURRENCY = "Currency";
    public static final String DICTIONARY_PAYMENT_METHOD = "PaymentMethod";
    public static final String DICTIONARY_FEE_TYPE = "FeeType";

    public List<MaterialPurchaseContractSummaryDto> aggregateDetails(MaterialPurchaseOrder order) {
        if (order == null || CollectionUtils.isEmpty(order.getItems())) {
            return Collections.emptyList();
        }

        Map<String, MaterialPurchaseContractSummaryDto> groupedMap = new LinkedHashMap<>();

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

    private void processDetail(MaterialPurchaseDetail detail, MaterialPurchaseOrder order, Map<String, MaterialPurchaseContractSummaryDto> groupedMap) {
        String key = buildGroupKey(detail);
        groupedMap.compute(key, (k, existing) -> {
            if (existing != null) {
                return mergeDetail(existing, detail);
            } else {
                return createSummary(detail, order);
            }
        });
    }

    private String buildGroupKey(MaterialPurchaseDetail detail) {
        return detail.getSupplierMaterial().getId() + "_" + detail.getPrice();
    }

    private MaterialPurchaseContractSummaryDto mergeDetail(MaterialPurchaseContractSummaryDto existing, MaterialPurchaseDetail detail) {
        BigDecimal existingQty = Optional.ofNullable(existing.getQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal newQty = Optional.ofNullable(detail.getQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal totalQty = existingQty.add(newQty);

        var merged = new MaterialPurchaseContractSummaryDto();
        merged.setSupplierMaterialId(existing.getSupplierMaterialId());
        merged.setSupplierMaterial(existing.getSupplierMaterial());
        merged.setPrice(existing.getPrice());
        merged.setQuantity(totalQty);
        merged.setUnitLabel(existing.getUnitLabel());
        return merged;
    }

    private MaterialPurchaseContractSummaryDto createSummary(MaterialPurchaseDetail detail, MaterialPurchaseOrder order) {
        var supplierMaterial = detail.getSupplierMaterial();

        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);

        var summary = new MaterialPurchaseContractSummaryDto();
        summary.setSupplierMaterialId(supplierMaterial != null ? supplierMaterial.getId() : null);
        summary.setSupplierMaterial(supplierMaterial != null ? supplierMaterialConverter.toVo(supplierMaterial) : null);
        summary.setPrice(detail.getPrice());
        summary.setQuantity(Optional.ofNullable(detail.getQuantity()).orElse(BigDecimal.ZERO));
        String unit = supplierMaterial != null ? supplierMaterial.getUnit() : null;
        summary.setUnitLabel(getDictLabel(DICTIONARY_MATERIAL_UNIT, unit));
        return summary;
    }

    /**
     * 获取字典项的显示文本
     * 通过指定字典将代码转换为显示文本
     *
     * @param dictionary 字典名称
     * @param code 字典代码
     * @return 显示文本，如果 code 为空或找不到对应的字典项，返回 "-" 或原始值
     */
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
}
