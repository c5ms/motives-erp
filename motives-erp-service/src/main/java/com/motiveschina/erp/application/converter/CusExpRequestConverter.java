package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CusExpRequestDto;
import com.motiveschina.erp.application.model.dto.CusExpRequestGoodDto;
import com.motiveschina.erp.application.model.vo.CusExpRequestVo;
import com.motiveschina.erp.domain.customs.export.CusExpRequest;
import com.motiveschina.erp.domain.customs.export.CusExpRequestGood;
import com.motiveschina.erp.domain.customs.export.CusExpRequestGoodRepository;
import com.motiveschina.erp.domain.customs.export.CusExpRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CusExpRequestConverter {

    private final CusExpRequestRepository cusExpRequestRepository;
    private final CusExpRequestGoodRepository cusExpRequestGoodRepository;
    private final CompanyProfileConverter companyProfileConverter;
    private final CustomerConverter customerConverter;
    private final FactoryConverter factoryConverter;

    public Optional<CusExpRequestDto> toDto(Long id) {
        if (id == null) return Optional.empty();
        return cusExpRequestRepository.findById(id).map(this::toDto);
    }

    public Optional<CusExpRequestVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return cusExpRequestRepository.findById(id).map(this::toVo);
    }

    public CusExpRequestVo toVo(CusExpRequest request) {
        if (request == null) return null;
        return CusExpRequestVo.builder()
            .id(request.getId())
            .no(request.getNo() != null ? request.getNo().toString() : null)
            .build();
    }

    public CusExpRequestDto toDto(CusExpRequest request) {
        if (request == null) return null;
        var goods = cusExpRequestGoodRepository.findByCusExpRequestId(request.getId());
        var companyProfileVo = request.getCompanyProfile() != null
            ? companyProfileConverter.toVo(request.getCompanyProfile().getId()).orElse(null)
            : null;
        var invoiceNos = request.getInvoiceNos() != null && !request.getInvoiceNos().isEmpty()
            ? new ArrayList<>(request.getInvoiceNos()) : null;
        return CusExpRequestDto.builder()
            .id(request.getId())
            .version(request.getVersion())
            .no(request.getNo() != null ? request.getNo().toString() : null)
            .invoiceNos(invoiceNos)
            .companyProfileId(request.getCompanyProfile() != null ? request.getCompanyProfile().getId() : null)
            .companyProfileVo(companyProfileVo)
            .exchangeRate(request.getExchangeRate())
            .cusExpDecId(request.getCusExpDecId())
            .status(request.getStatus() != null ? request.getStatus().name() : null)
            .goods(goods.stream().map(this::toGoodDto).collect(Collectors.toList()))
            .createAt(request.getCreateAt())
            .updateAt(request.getUpdateAt())
            .build();
    }

    public CusExpRequestGoodDto toGoodDto(CusExpRequestGood good) {
        if (good == null) return null;
        var customerVo = good.getCustomer() != null ? customerConverter.toVo(good.getCustomer().getId()).orElse(null) : null;
        var factoryVo = good.getFactory() != null ? factoryConverter.toVo(good.getFactory().getId()).orElse(null) : null;
        return CusExpRequestGoodDto.builder()
            .id(good.getId())
            .bulkShipmentId(good.getBulkShipmentId())
            .elementSeq(good.getElementSeq())
            .customerId(good.getCustomer() != null ? good.getCustomer().getId() : null)
            .customerVo(customerVo)
            .customsCompany(good.getCustomsCompany())
            .domesticSource(good.getDomesticSource())
            .warehouseNo(good.getWarehouseNo())
            .factoryId(good.getFactory() != null ? good.getFactory().getId() : null)
            .factoryVo(factoryVo)
            .rollOrBoxNo(good.getRollOrBoxNo())
            .customsQuantity(good.getCustomsQuantity())
            .packingMethod(good.getPackingMethod())
            .boxCount(good.getBoxCount())
            .netWeight(good.getNetWeight())
            .grossWeight(good.getGrossWeight())
            .totalVolume(good.getTotalVolume())
            .unit(good.getUnit())
            .hsCode(good.getHsCode())
            .customsProductName(good.getCustomsProductName())
            .englishProductName(good.getEnglishProductName())
            .purchaseMethod(good.getPurchaseMethod())
            .paymentMethod(good.getPaymentMethod())
            .exportUnitPrice(good.getExportUnitPrice())
            .exportTotalAmount(good.getExportTotalAmount())
            .exportRebateRate(good.getExportRebateRate())
            .englishUnit(good.getEnglishUnit())
            .exportUsdUnitPrice(good.getExportUsdUnitPrice())
            .exportUsdAmount(good.getExportUsdAmount())
            .remark(good.getRemark())
            .build();
    }
}
