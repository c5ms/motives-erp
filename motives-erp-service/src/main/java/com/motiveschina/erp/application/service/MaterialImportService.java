package com.motiveschina.erp.application.service;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.MaterialImportOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialImportDto;
import com.motiveschina.erp.application.model.query.MaterialImportQuery;
import com.motiveschina.erp.domain.shipment.material.MaterialImport;
import com.motiveschina.erp.domain.shipment.material.MaterialImportRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialImportService {

    private final MaterialImportRepository materialImportRepository;
    private final MaterialImportOrderConverter importOrderConverter;

    @Transactional(readOnly = true)
    public Page<MaterialImportDto> query(MaterialImportQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialImport.class)
            .and(StrUtil.isNotBlank(query.getImportOrderNo()),
                (root, q, b) -> b.like(root.get("materialImportOrder").get("no"), "%" + query.getImportOrderNo().trim() + "%"))
            .and(Objects.nonNull(query.getMaterialId()),
                (root, q, b) -> b.equal(root.get("material").get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getCompanyId()),
                (root, q, b) -> b.equal(root.get("company").get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getReceiveFactoryId()),
                (root, q, b) -> b.equal(root.get("receiveFactory").get("id"), query.getReceiveFactoryId()))
            .and(Objects.nonNull(query.getMaterialImportOrderStatus()),
                (root, q, b) -> b.equal(root.get("materialImportOrder").get("status"), query.getMaterialImportOrderStatus()))
            .and(Objects.nonNull(query.getGoodType()),
                (root, q, b) -> b.equal(root.get("materialImportOrder").get("goodType"), query.getGoodType()))
            .getSpec();

        var page = materialImportRepository.findAll(spec, pageable);
        var dtos = page.getContent().stream()
            .map(importOrderConverter::toMaterialImportDto)
            .collect(Collectors.toList());

        // 批量加载已复出口数量
        if (!dtos.isEmpty()) {
            var ids = dtos.stream().map(MaterialImportDto::getId).collect(Collectors.toList());
            var reExportedMap = loadReExportedQtyMap(ids);
            for (var dto : dtos) {
                var reExportedQty = reExportedMap.getOrDefault(dto.getId(), BigDecimal.ZERO);
                dto.setReExportedQty(reExportedQty);
                var importQty = dto.getImportQty();
                dto.setAvailableReExportQty(importQty != null ? importQty.subtract(reExportedQty) : BigDecimal.ZERO);
            }
        }

        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }

    private Map<Long, BigDecimal> loadReExportedQtyMap(java.util.List<Long> materialImportIds) {
        var rows = materialImportRepository.sumReExportedQtyByMaterialImportIds(materialImportIds);
        Map<Long, BigDecimal> map = new HashMap<>();
        for (Object[] row : rows) {
            var id = (Long) row[0];
            var qty = (BigDecimal) row[1];
            if (id != null && qty != null) {
                map.put(id, qty);
            }
        }
        return map;
    }
}
