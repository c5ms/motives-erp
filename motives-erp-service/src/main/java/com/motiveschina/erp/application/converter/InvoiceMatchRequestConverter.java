package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.InvoiceDto;
import com.motiveschina.erp.application.model.dto.InvoiceItemDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemInvoiceUsageDetailDto;
import com.motiveschina.erp.application.model.dto.InvoiceReceiptUsageDetailDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ProductionMaterialRequestVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.invoice.*;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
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
    private final MaterialBatchRepository materialBatchRepository;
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
        dto.setPickBatchRows(loadPickBatchRows(dto.getItems()));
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

    private List<PurchaseSettlementPickReceiptItemDto> loadPickBatchRows(List<InvoiceMatchRequestItemDto> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        var materialBatchIds = items.stream()
            .map(InvoiceMatchRequestItemDto::getMaterialBatchId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (materialBatchIds.isEmpty()) {
            return List.of();
        }
        var loaded = materialBatchRepository.findAllByIdInWithSettlementAndReceipt(materialBatchIds);
        Map<Long, MaterialBatch> byId = loaded.stream()
            .filter(x -> x.getId() != null)
            .collect(Collectors.toMap(MaterialBatch::getId, x -> x, (a, b) -> a));

        List<PurchaseSettlementPickReceiptItemDto> out = new ArrayList<>();
        for (Long id : materialBatchIds) {
            var it = byId.get(id);
            if (it == null) {
                continue;
            }
            var row = new PurchaseSettlementPickReceiptItemDto();
            row.setMaterialBatchId(it.getId());
            if (it.getPurchaseSettlement() != null) {
                row.setSettlementId(it.getPurchaseSettlement().getId());
                row.setSettlementNo(it.getPurchaseSettlement().getNo() != null ? it.getPurchaseSettlement().getNo().toString() : null);
            }
            if (it.getMaterialReceipt() != null) {
                row.setMaterialReceiptId(it.getMaterialReceipt().getId());
                row.setMaterialReceiptNo(it.getMaterialReceipt().getNo() != null ? it.getMaterialReceipt().getNo().toString() : null);
                if (it.getMaterialReceipt().getPurchaseOrder() != null && it.getMaterialReceipt().getPurchaseOrder().getNo() != null) {
                    row.setContractNo(it.getMaterialReceipt().getPurchaseOrder().getNo().toString());
                }
            }
            row.setMaterialBatch(toBatchDto(it));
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
        d.setMaterialBatchId(item.getMaterialBatchId());
        d.setMaterialReceiptId(item.getMaterialReceiptId());
        d.setSettlementId(item.getSettlementId());
        d.setInvoiceDetails(item.getInvoiceDetails() != null
            ? item.getInvoiceDetails().stream().map(this::allocationToDto).collect(Collectors.toList())
            : List.of());
        return d;
    }

    private InvoiceMatchRequestItemInvoiceUsageDetailDto allocationToDto(InvoiceUsageDetail a) {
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
            dto.setSettlementId(d.getSettlementId());
            dto.setMaterialReceiptId(d.getMaterialReceiptId());
            dto.setUsedAmountWithTax(d.getUsedAmountWithTax());
            out.add(dto);
        }
        return out;
    }

    private MaterialBatchDto toBatchDto(MaterialBatch item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialBatchDto.class);
        if (item.getPurchaseOrderEntry() != null) {
            dto.setPurchaseOrderEntryId(item.getPurchaseOrderEntry().getId());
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
