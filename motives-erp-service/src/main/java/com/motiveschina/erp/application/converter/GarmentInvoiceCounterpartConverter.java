package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.GarmentInvoiceCounterpartDto;
import com.motiveschina.erp.application.model.dto.GarmentInvoiceCounterpartItemDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.GarmentInvoiceCounterpart;
import com.motiveschina.erp.domain.financial.GarmentInvoiceCounterpartItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GarmentInvoiceCounterpartConverter {

    private final ModelMapper modelMapper;

    public GarmentInvoiceCounterpartDto toDto(GarmentInvoiceCounterpart entity) {
        if (entity == null) {
            return null;
        }
        var dto = new GarmentInvoiceCounterpartDto();
        dto.setId(entity.getId());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);

        if (entity.getShipment() != null) {
            dto.setShipmentId(entity.getShipment().getId());
            dto.setShipmentNo(entity.getShipment().getNo() != null ? entity.getShipment().getNo().toString() : null);
            dto.setInvoiceNo(entity.getShipment().getInvoiceNo());
            dto.setShipDate(entity.getShipment().getShipDate());
            dto.setShipQuantity(entity.getShipment().getShipQuantity());
            dto.setSettledQty(entity.getShipment().getSettledQty());
            dto.setSettledUnitPrice(entity.getShipment().getSettledUnitPrice());
            dto.setTotalFeeAmount(entity.getShipment().getTotalFeeAmount());
        }

        if (entity.getCompany() != null) {
            dto.setCompany(modelMapper.map(entity.getCompany(), CompanyVo.class));
        }
        if (entity.getOutboundFactory() != null) {
            dto.setOutboundFactory(modelMapper.map(entity.getOutboundFactory(), FactoryVo.class));
        }
        if (entity.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(entity.getCustomer(), CustomerVo.class));
        }
        if (entity.getStyle() != null) {
            dto.setStyle(modelMapper.map(entity.getStyle(), StyleVo.class));
        }

        dto.setStatus(entity.getStatus() != null ? entity.getStatus().name() : null);
        dto.setMaterialTotalAmount(entity.getMaterialTotalAmount());
        dto.setProcessingAmount(entity.getProcessingAmount());
        dto.setCounterpartAmount(entity.getCounterpartAmount());
        dto.setCounterpartDate(entity.getCounterpartDate());
        dto.setOperator(entity.getOperator());
        dto.setRemark(entity.getRemark());

        if (entity.getItems() != null) {
            dto.setItems(entity.getItems().stream()
                .map(this::toItemDto)
                .collect(Collectors.toList()));
        }

        dto.setCanEdit(entity.canEdit());
        dto.setCanSubmit(entity.canSubmit());
        dto.setCanRevoke(entity.canRevoke());
        dto.setCanDelete(entity.canDelete());

        BigDecimal difference = BigDecimal.ZERO;
        if (entity.getCounterpartAmount() != null) {
            BigDecimal total = BigDecimal.ZERO;
            if (entity.getMaterialTotalAmount() != null) {
                total = total.add(entity.getMaterialTotalAmount());
            }
            if (entity.getProcessingAmount() != null) {
                total = total.add(entity.getProcessingAmount());
            }
            difference = entity.getCounterpartAmount().subtract(total);
        }
        dto.setDifferenceAmount(difference);

        return dto;
    }

    public GarmentInvoiceCounterpartItemDto toItemDto(GarmentInvoiceCounterpartItem item) {
        if (item == null) {
            return null;
        }
        var dto = new GarmentInvoiceCounterpartItemDto();
        dto.setId(item.getId());
        dto.setMaterialCostId(item.getMaterialCost() != null ? item.getMaterialCost().getId() : null);

        if (item.getMaterial() != null) {
            dto.setMaterial(modelMapper.map(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplier(modelMapper.map(item.getSupplier(), SupplierVo.class));
        }
        if (item.getFactory() != null) {
            dto.setFactory(modelMapper.map(item.getFactory(), FactoryVo.class));
        }
        if (item.getCompany() != null) {
            dto.setCompany(modelMapper.map(item.getCompany(), CompanyVo.class));
        }

        dto.setMaterialColor(item.getMaterialColor());
        dto.setContractNo(item.getContractNo());
        
        if (item.getMaterialCost() != null 
            && item.getMaterialCost().getReceiptItem() != null
            && item.getMaterialCost().getReceiptItem().getReceipt() != null) {
            var receiptNo = item.getMaterialCost().getReceiptItem().getReceipt().getNo();
            dto.setReceiptNo(receiptNo != null ? receiptNo.toString() : null);
        }
        
        dto.setCurrency(item.getCurrency());
        dto.setQty(item.getQty());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setCounterpartAmount(item.getCounterpartAmount());
        dto.setCounterpartUnitPrice(item.getCounterpartUnitPrice());

        if (item.getMaterialCost() != null && item.getMaterialCost().getReceiptItem() != null) {
            dto.setInvoiceStatus(item.getMaterialCost().getReceiptItem().getInvoiceStatus() != null
                ? item.getMaterialCost().getReceiptItem().getInvoiceStatus().name() : null);
            dto.setInvoicedAmount(item.getMaterialCost().getReceiptItem().getInvoicedAmount());
        }

        dto.setRemark(item.getRemark());
        return dto;
    }

    public GarmentInvoiceCounterpartDto toDtoWithInvoiceMatch(
        GarmentInvoiceCounterpart entity,
        Map<Long, List<String>> invoiceMatchInfoMap
    ) {
        var dto = toDto(entity);
        if (dto.getItems() != null && invoiceMatchInfoMap != null) {
            for (var itemDto : dto.getItems()) {
                var receiptItemId = extractReceiptItemId(entity, itemDto.getId());
                if (receiptItemId != null && invoiceMatchInfoMap.containsKey(receiptItemId)) {
                    itemDto.setInvoiceNos(invoiceMatchInfoMap.get(receiptItemId));
                }
            }
            calculateInvoiceSummary(dto);
        }
        return dto;
    }

    private Long extractReceiptItemId(GarmentInvoiceCounterpart entity, Long itemId) {
        return entity.getItems().stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .map(i -> i.getMaterialCost() != null && i.getMaterialCost().getReceiptItem() != null
                ? i.getMaterialCost().getReceiptItem().getId() : null)
            .orElse(null);
    }

    public void calculateInvoiceSummary(GarmentInvoiceCounterpartDto dto) {
        var items = dto.getItems();
        if (items == null || items.isEmpty()) return;

        int invoiced = 0, uninvoiced = 0;
        for (var item : items) {
            if ("FULL".equals(item.getInvoiceStatus())) {
                invoiced++;
            } else if ("NONE".equals(item.getInvoiceStatus())) {
                uninvoiced++;
            }
        }

        dto.setInvoicedItemCount(invoiced);
        dto.setUninvoicedItemCount(uninvoiced);

        if (uninvoiced == items.size()) {
            dto.setTotalInvoiceStatus("NONE_INVOICED");
        } else if (invoiced == items.size()) {
            dto.setTotalInvoiceStatus("ALL_INVOICED");
        } else {
            dto.setTotalInvoiceStatus("PARTIAL_INVOICED");
        }
    }
}