package com.motiveschina.erp.application.service;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.MaterialBatchConverter;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.query.MaterialBatchQuery;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.core.model.CustomsProgress;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialBatchService {

    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialBatchConverter materialBatchConverter;

    @Transactional(readOnly = true)
    public Page<MaterialBatchDto> query(MaterialBatchQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialBatch.class)
            .and(StrUtil.isNotBlank(query.getMaterialReceiptNo()),
                (root, q, b) -> b.like(root.get(MaterialBatch.Fields.materialReceipt).get("no"), "%" + query.getMaterialReceiptNo().trim() + "%"))
            .and(StrUtil.isNotBlank(query.getPurchaseOrderNo()),
                (root, q, b) -> b.like(root.get(MaterialBatch.Fields.purchaseOrderEntry).get("purchaseOrder").get("no"), "%" + query.getPurchaseOrderNo().trim() + "%"))
            .and(StrUtil.isNotBlank(query.getBulkOrderNo()),
                (root, q, b) -> b.like(root.get(MaterialBatch.Fields.bulkOrder).get("no"), "%" + query.getBulkOrderNo().trim() + "%"))
            .and(Objects.nonNull(query.getMaterialId()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.material).get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getCustomerId()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getReceiveFactoryId()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.receiveFactory).get("id"), query.getReceiveFactoryId()))
            .and(Objects.nonNull(query.getCompanyId()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getStyleId()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getSettlementProgress()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.settlementProgress), query.getSettlementProgress()))
            .and(Objects.nonNull(query.getInvoiceProgress()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.invoiceProgress), query.getInvoiceProgress()))
            .and(Objects.nonNull(query.getShipmentProgress()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.shipmentProgress), query.getShipmentProgress()))
            .and(Objects.nonNull(query.getCustomsProgress()),
                (root, q, b) -> b.equal(root.get(MaterialBatch.Fields.customsProgress), query.getCustomsProgress()))
            .getSpec();

        return materialBatchRepository.findAll(spec, pageable).map(materialBatchConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialBatchDto> getById(Long id) {
        return materialBatchRepository.findById(id).map(materialBatchConverter::toDto);
    }
}
