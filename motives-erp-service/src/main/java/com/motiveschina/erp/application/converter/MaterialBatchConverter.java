package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class MaterialBatchConverter {

    public MaterialBatchDto toDto(MaterialBatch item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialBatchDto.class);
        if (item.getPurchaseOrderEntry() != null) {
            dto.setPurchaseOrderEntryId(item.getPurchaseOrderEntry().getId());
            if (item.getPurchaseOrderEntry().getPurchaseOrder() != null) {
                dto.setPurchaseOrder(BeanUtil.copyProperties(item.getPurchaseOrderEntry().getPurchaseOrder(), PurchaseOrderVo.class));
            }
        }
        if (item.getMaterial() != null) {
            dto.setMaterialId(item.getMaterial().getId());
            dto.setMaterial(BeanUtil.copyProperties(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplierId(item.getSupplier().getId());
            dto.setSupplier(BeanUtil.copyProperties(item.getSupplier(), SupplierVo.class));
        }
        if (item.getMaterialReceipt() != null) {
            dto.setMaterialReceiptId(item.getMaterialReceipt().getId());
            dto.setMaterialReceiptNo(item.getMaterialReceipt().getNo() != null ? item.getMaterialReceipt().getNo().toString() : null);
            dto.setMaterialReceiptBatchDate(item.getMaterialReceipt().getBatchDate());
            dto.setMaterialReceiptStatus(item.getMaterialReceipt().getStatus() != null ? item.getMaterialReceipt().getStatus().name() : null);
        }
        if (item.getProductionMaterialRequest() != null) {
            dto.setProductionMaterialRequestId(item.getProductionMaterialRequest().getId());
            dto.setProductionMaterialRequest(BeanUtil.copyProperties(item.getProductionMaterialRequest(), ProductionMaterialRequestVo.class));
        }
        if (item.getProductionSchedule() != null) {
            dto.setProductionScheduleId(item.getProductionSchedule().getId());
            dto.setProductionSchedule(BeanUtil.copyProperties(item.getProductionSchedule(), ProductionScheduleVo.class));
        }
        if (item.getReceiveFactory() != null) {
            dto.setReceiveFactoryId(item.getReceiveFactory().getId());
            dto.setReceiveFactory(BeanUtil.copyProperties(item.getReceiveFactory(), FactoryVo.class));
        }
        if (item.getCustomer() != null) {
            dto.setCustomerId(item.getCustomer().getId());
            dto.setCustomer(BeanUtil.copyProperties(item.getCustomer(), CustomerVo.class));
        }
        if (item.getStyle() != null) {
            dto.setStyleId(item.getStyle().getId());
            dto.setStyle(BeanUtil.copyProperties(item.getStyle(), StyleVo.class));
        }
        if (item.getBulkOrder() != null) {
            dto.setBulkOrderId(item.getBulkOrder().getId());
            dto.setBulkOrder(BeanUtil.copyProperties(item.getBulkOrder(), BulkOrderVo.class));
        }
        if (item.getVasBom() != null) {
            dto.setVasBomId(item.getVasBom().getId());
            dto.setVasBom(BeanUtil.copyProperties(item.getVasBom(), VasBomVo.class));
        }
        if (item.getVasBomItem() != null) {
            dto.setVasBomItemId(item.getVasBomItem().getId());
            dto.setVasBomItem(BeanUtil.copyProperties(item.getVasBomItem(), VasBomItemVo.class));
        }
        if (item.getBulkBom() != null) {
            dto.setBulkBomId(item.getBulkBom().getId());
            dto.setBulkBom(BeanUtil.copyProperties(item.getBulkBom(), BulkBomVo.class));
        }
        if (item.getBulkMaterial() != null) {
            dto.setBulkMaterialId(item.getBulkMaterial().getId());
            dto.setBulkMaterial(BeanUtil.copyProperties(item.getBulkMaterial(), BulkMaterialVo.class));
        }
        if (item.getCompany() != null) {
            dto.setCompanyId(item.getCompany().getId());
            dto.setCompany(BeanUtil.copyProperties(item.getCompany(), CompanyVo.class));
        }
        dto.setShipmentProgress(item.getShipmentProgress());
        dto.setCustomsProgress(item.getCustomsProgress());
        dto.setInvoiceProgress(item.getInvoiceProgress());
        dto.setSettlementProgress(item.getSettlementProgress());
        dto.setReceiveStatus(item.getReceiveStatus());

        dto.setFees(Collections.emptyList());

        return dto;
    }
}
