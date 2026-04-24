package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class MaterialPurchaseReceiptItemConverter {

    public MaterialPurchaseReceiptItemDto toDto(MaterialPurchaseReceiptItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialPurchaseReceiptItemDto.class);
        if (item.getContractEntry() != null) {
            dto.setContractEntryId(item.getContractEntry().getId());
        }
        if (item.getMaterial() != null) {
            dto.setMaterialId(item.getMaterial().getId());
            dto.setMaterial(BeanUtil.copyProperties(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplierId(item.getSupplier().getId());
            dto.setSupplier(BeanUtil.copyProperties(item.getSupplier(), SupplierVo.class));
        }
        if (item.getReceipt() != null) {
            dto.setReceiptId(item.getReceipt().getId());
            dto.setReceiptNo(item.getReceipt().getNo() != null ? item.getReceipt().getNo().toString() : null);
            dto.setReceiptBatchDate(item.getReceipt().getBatchDate());
            dto.setReceiptStatus(item.getReceipt().getStatus() != null ? item.getReceipt().getStatus().name() : null);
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
        if (item.getContractEntry() != null && item.getContractEntry().getContract() != null) {
            var contract = item.getContractEntry().getContract();
            if (contract.getCompany() != null) {
                dto.setCompany(BeanUtil.copyProperties(contract.getCompany(), CompanyVo.class));
            }
        }

        dto.setFees(Collections.emptyList());

        return dto;
    }
}
