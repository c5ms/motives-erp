package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CusExpRequestDto;
import com.motiveschina.erp.application.model.dto.CusExpRequestGoodDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CusExpRequestVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.customs.export.CusExpRequest;
import com.motiveschina.erp.domain.customs.export.CusExpRequestGood;
import com.motiveschina.erp.domain.customs.export.CusExpRequestGoodRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CusExpRequestConverter {

    private final CusExpRequestGoodRepository cusExpRequestGoodRepository;
    private final ModelMapper modelMapper;


    public CusExpRequestVo toVo(CusExpRequest request) {
        if (request == null) return null;
        return modelMapper.map(request, CusExpRequestVo.class);
    }

    public CusExpRequestDto toDto(CusExpRequest request) {
        if (request == null) return null;
        var goods = cusExpRequestGoodRepository.findByCusExpRequestId(request.getId());
        var invoiceNos = request.getInvoiceNos() != null && !request.getInvoiceNos().isEmpty() ? new ArrayList<>(request.getInvoiceNos()) : null;
        return new CusExpRequestDto()
            .setId(request.getId())
            .setVersion(request.getVersion())
            .setNo(request.getNo() != null ? request.getNo().toString() : null)
            .setInvoiceNos(invoiceNos)
            .setCompanyId(request.getCompany() != null ? request.getCompany().getId() : null)
            .setCompanyVo(Optional.ofNullable(request.getCompany()).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setCurrency(request.getCurrency())
            .setExchangeRate(request.getExchangeRate())
            .setCusExpDecId(request.getCusExpDecId())
            .setStatus(request.getStatus() != null ? request.getStatus().name() : null)
            .setGoods(goods.stream().map(this::toGoodDto).toList())
            .setCreateAt(request.getCreateAt())
            .setUpdateAt(request.getUpdateAt());
    }

    public CusExpRequestGoodDto toGoodDto(CusExpRequestGood good) {
        if (good == null) return null;
        return new CusExpRequestGoodDto()
            .setId(good.getId())
            .setBulkShipmentId(good.getBulkShipmentId())
            .setElementSeq(good.getElementSeq())
            .setCustomerId(good.getCustomer() != null ? good.getCustomer().getId() : null)
            .setCustomerVo(Optional.ofNullable(good.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setCustomsCompany(good.getCustomsCompany())
            .setDomesticSource(good.getDomesticSource())
            .setWarehouseNo(good.getWarehouseNo())
            .setFactoryId(good.getFactory() != null ? good.getFactory().getId() : null)
            .setFactoryVo(Optional.ofNullable(good.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setRollOrBoxNo(good.getRollOrBoxNo())
            .setCustomsQuantity(good.getCustomsQuantity())
            .setPackingMethod(good.getPackingMethod())
            .setBoxCount(good.getBoxCount())
            .setNetWeight(good.getNetWeight())
            .setGrossWeight(good.getGrossWeight())
            .setTotalVolume(good.getTotalVolume())
            .setUnit(good.getUnit())
            .setHsCode(good.getHsCode())
            .setCustomsProductName(good.getCustomsProductName())
            .setEnglishProductName(good.getEnglishProductName())
            .setPurchaseMethod(good.getPurchaseMethod())
            .setPaymentMethod(good.getPaymentMethod())
            .setExportUnitPrice(good.getExportUnitPrice())
            .setExportTotalAmount(good.getExportTotalAmount())
            .setExportRebateRate(good.getExportRebateRate())
            .setEnglishUnit(good.getEnglishUnit())
            .setExportUsdUnitPrice(good.getExportUsdUnitPrice())
            .setExportUsdAmount(good.getExportUsdAmount())
            .setRemark(good.getRemark());
    }
}
