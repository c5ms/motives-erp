package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.AvailableShipmentDto;
import com.motiveschina.erp.application.model.dto.InvoiceDto;
import com.motiveschina.erp.application.model.dto.MaterialInvoiceCounterpartRegisterDto;
import com.motiveschina.erp.application.model.dto.MaterialInvoiceCounterpartRegisterItemDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.financial.MaterialInvoiceCounterpartRegister;
import com.motiveschina.erp.domain.financial.MaterialInvoiceCounterpartRegisterItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MaterialInvoiceCounterpartRegisterConverter {

    private final ModelMapper modelMapper;
    private final InvoiceRepository invoiceRepository;

    public MaterialInvoiceCounterpartRegisterDto toDto(MaterialInvoiceCounterpartRegister entity) {
        if (entity == null) {
            return null;
        }
        var dto = new MaterialInvoiceCounterpartRegisterDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setCompanyId(entity.getCompany() != null ? entity.getCompany().getId() : null);
        dto.setCompany(entity.getCompany() != null ? modelMapper.map(entity.getCompany(), CompanyVo.class) : null);
        dto.setPaymentFactoryId(entity.getPaymentFactory() != null ? entity.getPaymentFactory().getId() : null);
        dto.setPaymentFactory(entity.getPaymentFactory() != null ? modelMapper.map(entity.getPaymentFactory(), FactoryVo.class) : null);
        dto.setStatus(entity.getStatus());
        dto.setMaterialInvoiceAmount(entity.getMaterialInvoiceAmount());
        dto.setProcessingInvoiceAmount(entity.getProcessingInvoiceAmount());
        dto.setGarmentInvoiceAmount(entity.getGarmentInvoiceAmount());
        dto.setGarmentInvoiceIds(entity.getGarmentInvoiceIds() != null ? List.copyOf(entity.getGarmentInvoiceIds()) : List.of());
        dto.setValidationStatus(entity.getValidationStatus());
        dto.setDifferenceAmount(entity.getDifferenceAmount());
        dto.setRemark(entity.getRemark());
        dto.setBulkShipmentIds(entity.getBulkShipmentIds() != null ? List.copyOf(entity.getBulkShipmentIds()) : List.of());
        dto.setBulkMaterialCostIds(entity.getBulkMaterialCostIds() != null ? List.copyOf(entity.getBulkMaterialCostIds()) : List.of());
        dto.setRegisterDate(entity.getRegisterDate());
        dto.setRegistrant(entity.getRegistrant());
        if (entity.getItems() != null) {
            dto.setItems(entity.getItems().stream()
                .sorted(Comparator.comparing(MaterialInvoiceCounterpartRegisterItem::getId, Comparator.nullsLast(Long::compareTo)))
                .map(this::itemToDto)
                .collect(Collectors.toList()));
        }
        return dto;
    }

    public MaterialInvoiceCounterpartRegisterDto toEnrichedDto(MaterialInvoiceCounterpartRegister entity) {
        var dto = toDto(entity);
        if (dto == null) {
            return null;
        }
        dto.setGarmentInvoices(loadInvoices(dto.getGarmentInvoiceIds()));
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
        return dto;
    }

    private MaterialInvoiceCounterpartRegisterItemDto itemToDto(MaterialInvoiceCounterpartRegisterItem item) {
        var d = new MaterialInvoiceCounterpartRegisterItemDto();
        d.setId(item.getId());
        d.setMaterialCostId(item.getMaterialCost() != null ? item.getMaterialCost().getId() : null);
        d.setCounterpartAmount(item.getCounterpartAmount());
        d.setRemark(item.getRemark());
        return d;
    }

    public AvailableShipmentDto toAvailableShipmentDto(BulkShipment shipment) {
        if (shipment == null) {
            return null;
        }
        var dto = new AvailableShipmentDto();
        dto.setId(shipment.getId());
        dto.setNo(shipment.getNo() != null ? shipment.getNo().toString() : null);
        dto.setInvoiceNo(shipment.getInvoiceNo());
        dto.setShipDate(shipment.getShipDate());
        dto.setShipQuantity(shipment.getShipQuantity());
        dto.setShippingUnitPrice(shipment.getShippingUnitPrice());
        dto.setTotalAmount(shipment.getTotalAmount());
        dto.setSettledAmount(shipment.getSettledAmount());
        dto.setTotalFeeAmount(shipment.getTotalFeeAmount());
        dto.setMaterialCostUsd(shipment.getMaterialCostUsd());
        dto.setIsSettled(shipment.getIsSettled());
        dto.setIsCost(shipment.getIsCost());
        
        if (shipment.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(shipment.getCustomer(), com.motiveschina.erp.application.model.vo.CustomerVo.class));
        }
        if (shipment.getStyle() != null) {
            dto.setStyle(modelMapper.map(shipment.getStyle(), com.motiveschina.erp.application.model.vo.StyleVo.class));
        }
        if (shipment.getBulkOrder() != null) {
            dto.setBulkOrder(modelMapper.map(shipment.getBulkOrder(), com.motiveschina.erp.application.model.vo.BulkOrderVo.class));
        }
        if (shipment.getOutboundFactory() != null) {
            dto.setOutboundFactory(modelMapper.map(shipment.getOutboundFactory(), FactoryVo.class));
        }
        if (shipment.getTakingFactory() != null) {
            dto.setTakingFactory(modelMapper.map(shipment.getTakingFactory(), FactoryVo.class));
        }
        
        return dto;
    }
}