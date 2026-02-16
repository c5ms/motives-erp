package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestItemDto;
import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialRequestItemVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialRequestConverter {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final ModelMapper modelMapper;

    public MaterialRequestDto toDto(MaterialRequest plan) {
        if (plan == null) return null;
        var qty = plan.getQuantity();
        var materialId = plan.getMaterial() != null ? plan.getMaterial().getId() : null;
        var supplierId = plan.getSupplier() != null ? plan.getSupplier().getId() : null;
        var customerId = plan.getCustomer() != null ? plan.getCustomer().getId() : null;
        return modelMapper.map(plan, MaterialRequestDto.class)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setDemandQty(qty.getDemandQty())
            .setPurchaseQty(qty.getPurchaseQty())
            .setTransferQty(qty.getTransferQty())
            .setPendingQty(qty.getPendingQty())
            .setBulkMaterial(Optional.ofNullable(plan.getBulkMaterialId()).flatMap(bulkMaterialRepository::findById).map(m -> modelMapper.map(m, BulkMaterialVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(plan.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseOrder(Optional.ofNullable(plan.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setItems(toItemDtos(plan.getItems()));
    }

    public MaterialRequestItemVo toPlanItemVo(MaterialRequestItem item) {
        if (item == null) {
            return null;
        }
        var plan = item.getPlan();
        var planQty = plan != null ? plan.getQuantity() : null;
        return modelMapper.map(item, MaterialRequestItemVo.class)
            .setPurchaseQty(planQty != null ? planQty.getPurchaseQty() : BigDecimal.ZERO)
            .setTransferQty(planQty != null ? planQty.getTransferQty() : BigDecimal.ZERO)
            .setPendingQty(planQty != null ? planQty.getPendingQty() : BigDecimal.ZERO);
    }

    private List<MaterialRequestItemDto> toItemDtos(List<MaterialRequestItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialRequestItemDto toItemDto(MaterialRequestItem item) {
        if (item == null) {
            return null;
        }
        return modelMapper.map(item, MaterialRequestItemDto.class)
            .setPlanId(item.getPlan() != null ? item.getPlan().getId() : null)
            .setCustomerId(item.getCustomer() != null ? item.getCustomer().getId() : null);
    }

}
