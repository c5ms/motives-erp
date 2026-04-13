package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.InvoiceDto;
import com.motiveschina.erp.application.model.dto.InvoiceItemDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemInvoiceUsageDetailDto;
import com.motiveschina.erp.application.model.dto.InvoiceReceiptUsageDetailDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ProductionMaterialRequestVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceItem;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequest;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestItem;
import com.motiveschina.erp.domain.financial.InvoiceReceiptUsageDetail;
import com.motiveschina.erp.domain.financial.InvoiceReceiptUsageDetailRepository;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InvoiceMatchRequestConverter {

    private final ModelMapper modelMapper;
    private final InvoiceRepository invoiceRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final InvoiceReceiptUsageDetailRepository invoiceReceiptUsageDetailRepository;

    public InvoiceMatchRequestDto toDto(InvoiceMatchRequest entity) {
        if (entity == null) {
            return null;
        }
        var dto = new InvoiceMatchRequestDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setSupplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null);
        dto.setSupplier(entity.getSupplier() != null ? modelMapper.map(entity.getSupplier(), SupplierVo.class) : null);
        dto.setSettlementTotalAmount(entity.getSettlementTotalAmount());
        dto.setInvoiceTotalAmount(entity.getInvoiceTotalAmount());
        dto.setMatchedInvoiceTotalAmount(entity.getMatchedInvoiceTotalAmount());
        dto.setInvoiceIds(entity.getInvoiceIds() != null ? List.copyOf(entity.getInvoiceIds()) : List.of());
        dto.setStatus(entity.getStatus());
        if (entity.getItems() != null) {
            dto.setItems(entity.getItems().stream()
                .sorted(Comparator.comparing(InvoiceMatchRequestItem::getId, Comparator.nullsLast(Long::compareTo)))
                .map(this::itemToDto)
                .collect(Collectors.toList()));
        }
        return dto;
    }

    public InvoiceMatchRequestDto toEnrichedDto(InvoiceMatchRequest entity) {
        var dto = toDto(entity);
        if (dto == null) {
            return null;
        }
        dto.setInvoices(loadInvoices(dto.getInvoiceIds()));
        dto.setPickReceiptItemRows(loadPickReceiptItemRows(dto.getItems()));
        return dto;
    }

    private List<InvoiceDto> loadInvoices(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        var norm = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (norm.isEmpty()) {
            return List.of();
        }
        var byId = invoiceRepository.findAllById(norm).stream()
            .filter(x -> x.getId() != null)
            .collect(Collectors.toMap(Invoice::getId, x -> x, (a, b) -> a));
        List<InvoiceDto> out = new ArrayList<>();
        for (Long id : norm) {
            var inv = byId.get(id);
            if (inv == null) {
                continue;
            }
            var d = toInvoiceDto(inv);
            d.setItems(List.of());
            out.add(d);
        }
        return out;
    }

    private List<MaterialPurchaseSettlementPickReceiptItemDto> loadPickReceiptItemRows(List<InvoiceMatchRequestItemDto> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        var receiptItemIds = items.stream()
            .map(InvoiceMatchRequestItemDto::getMaterialPurchaseReceiptItemId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (receiptItemIds.isEmpty()) {
            return List.of();
        }
        var loaded = materialPurchaseReceiptItemRepository.findAllByIdInWithSettlementAndReceipt(receiptItemIds);
        Map<Long, MaterialPurchaseReceiptItem> byId = loaded.stream()
            .filter(x -> x.getId() != null)
            .collect(Collectors.toMap(MaterialPurchaseReceiptItem::getId, x -> x, (a, b) -> a));

        List<MaterialPurchaseSettlementPickReceiptItemDto> out = new ArrayList<>();
        for (Long id : receiptItemIds) {
            var it = byId.get(id);
            if (it == null) {
                continue;
            }
            var row = new MaterialPurchaseSettlementPickReceiptItemDto();
            row.setReceiptItemId(it.getId());
            if (it.getSettlement() != null) {
                row.setSettlementId(it.getSettlement().getId());
                row.setSettlementNo(it.getSettlement().getNo() != null ? it.getSettlement().getNo().toString() : null);
            }
            if (it.getReceipt() != null) {
                row.setReceiptId(it.getReceipt().getId());
                row.setReceiptNo(it.getReceipt().getNo() != null ? it.getReceipt().getNo().toString() : null);
                if (it.getReceipt().getContract() != null && it.getReceipt().getContract().getNo() != null) {
                    row.setContractNo(it.getReceipt().getContract().getNo().toString());
                }
            }
            row.setItem(toReceiptItemDto(it));
            out.add(row);
        }
        return out;
    }

    private InvoiceMatchRequestItemDto itemToDto(InvoiceMatchRequestItem item) {
        var d = new InvoiceMatchRequestItemDto();
        d.setId(item.getId());
        d.setVersion(item.getVersion());
        d.setCreateAt(item.getCreateAt());
        d.setUpdateAt(item.getUpdateAt());
        d.setMaterialPurchaseReceiptItemId(item.getMaterialPurchaseReceiptItemId());
        d.setMaterialPurchaseReceiptId(item.getMaterialPurchaseReceiptId());
        d.setMaterialPurchaseSettlementId(item.getMaterialPurchaseSettlementId());
        d.setInvoiceDetails(item.getInvoiceDetails() != null
            ? item.getInvoiceDetails().stream().map(this::allocationToDto).collect(Collectors.toList())
            : List.of());
        return d;
    }

    private InvoiceMatchRequestItemInvoiceUsageDetailDto allocationToDto(com.motiveschina.erp.domain.financial.InvoiceUsageDetail a) {
        var d = new InvoiceMatchRequestItemInvoiceUsageDetailDto();
        if (a == null) {
            return d;
        }
        d.setInvoiceId(a.getInvoiceId());
        d.setUsedAmountWithTax(a.getUsedAmountWithTax());
        return d;
    }

    private InvoiceDto toInvoiceDto(Invoice entity) {
        if (entity == null) {
            return null;
        }
        var dto = new InvoiceDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setStatus(entity.getStatus());

        dto.setInvoiceNo(entity.getInvoiceNo());
        dto.setInvoiceDate(entity.getInvoiceDate());
        dto.setBuyName(entity.getBuyName());
        dto.setBuyNo(entity.getBuyNo());
        dto.setSellName(entity.getSellName());
        dto.setSellNo(entity.getSellNo());
        dto.setAmount(entity.getAmount());
        dto.setTax(entity.getTax());
        dto.setTaxRate(entity.getTaxRate());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setMatchedAmount(entity.getMatchedAmount());
        dto.setSurplusAmount(entity.getSurplusAmount());
        dto.setRemarks(entity.getRemarks());
        dto.setFileName(entity.getFileName());

        List<InvoiceItemDto> itemDtos = new ArrayList<>();
        List<InvoiceItem> items = entity.getItems();
        if (items != null) {
            for (InvoiceItem it : items) {
                itemDtos.add(toInvoiceItemDto(it));
            }
        }
        dto.setItems(itemDtos);

        var usageDetails = invoiceReceiptUsageDetailRepository.findAllByInvoiceId(entity.getId());
        dto.setUsageDetails(buildUsageDetailDtos(usageDetails));

        return dto;
    }

    private InvoiceItemDto toInvoiceItemDto(InvoiceItem item) {
        var d = new InvoiceItemDto();
        d.setId(item.getId());
        d.setVersion(item.getVersion());
        d.setName(item.getName());
        d.setSize(item.getSize());
        d.setUnit(item.getUnit());
        d.setNumber(item.getNumber());
        d.setPrice(item.getPrice());
        d.setAmount(item.getAmount());
        d.setRate(item.getRate());
        d.setTax(item.getTax());
        return d;
    }

    private List<InvoiceReceiptUsageDetailDto> buildUsageDetailDtos(List<InvoiceReceiptUsageDetail> details) {
        if (details == null || details.isEmpty()) {
            return new ArrayList<>();
        }
        List<InvoiceReceiptUsageDetailDto> out = new ArrayList<>();
        for (var d : details) {
            var dto = new InvoiceReceiptUsageDetailDto();
            dto.setMaterialPurchaseSettlementId(d.getMaterialPurchaseSettlementId());
            dto.setMaterialPurchaseReceiptId(d.getMaterialPurchaseReceiptId());
            dto.setUsedAmountWithTax(d.getUsedAmountWithTax());
            out.add(dto);
        }
        return out;
    }

    private MaterialPurchaseReceiptItemDto toReceiptItemDto(MaterialPurchaseReceiptItem item) {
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
        
        dto.setFees(Collections.emptyList());
        
        return dto;
    }
}
