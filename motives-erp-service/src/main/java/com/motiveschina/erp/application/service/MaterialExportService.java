package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialExportConverter;
import com.motiveschina.erp.application.model.dto.MaterialExportDto;
import com.motiveschina.erp.application.model.query.MaterialExportQuery;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.shipment.material.MaterialExportOrderRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialExportRepository;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialExportService {

    private final MaterialExportRepository materialExportRepository;
    private final MaterialExportOrderRepository materialExportOrderRepository;
    private final MaterialExportConverter exportConverter;

    @Transactional(readOnly = true)
    public Page<MaterialExportDto> query(MaterialExportQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialExport.class)
            .and(Objects.nonNull(query.getMaterialId()),
                (root, q, b) -> b.equal(root.get("material").get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getCompanyId()),
                (root, q, b) -> b.equal(root.get("company").get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getReceiveFactoryId()),
                (root, q, b) -> b.equal(root.get("receiveFactory").get("id"), query.getReceiveFactoryId()))
            .and(Objects.nonNull(query.getExportType()),
                (root, q, b) -> b.equal(root.get("exportType"), query.getExportType()))
            .and(Objects.nonNull(query.getIsStocked()),
                (root, q, b) -> b.equal(root.get("isStocked"), query.getIsStocked()))
            .and(Objects.nonNull(query.getIsSupplierSelfDeclaration()),
                (root, q, b) -> b.equal(root.get("isSupplierSelfDeclaration"), query.getIsSupplierSelfDeclaration()))
            .getSpec();

        var page = materialExportRepository.findAll(spec, pageable);
        var dtos = page.getContent().stream()
            .map(exportConverter::toDto)
            .collect(Collectors.toList());

        // 批量加载物料出口单信息（编号 + 状态）
        if (!dtos.isEmpty()) {
            var orderIds = dtos.stream()
                .map(MaterialExportDto::getMaterialExportOrderId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
            if (!orderIds.isEmpty()) {
                var orders = materialExportOrderRepository.findAllById(orderIds);
                var orderMap = orders.stream()
                    .collect(Collectors.toMap(AbstractDomainRoot::getId, Function.identity()));
                for (var dto : dtos) {
                    var order = orderMap.get(dto.getMaterialExportOrderId());
                    if (order != null) {
                        dto.setMaterialExportOrderNo(order.getNo() != null ? order.getNo().toString() : null);
                        dto.setMaterialExportOrderStatus(order.getStatus() != null ? order.getStatus().name() : null);
                    }
                }
            }
        }

        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }
}
