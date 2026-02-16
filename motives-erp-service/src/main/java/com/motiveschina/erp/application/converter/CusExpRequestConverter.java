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
import com.motiveschina.erp.domain.customs.export.CusExpRequestRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CusExpRequestConverter {

    private final CusExpRequestRepository cusExpRequestRepository;
    private final CusExpRequestGoodRepository cusExpRequestGoodRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final ModelMapper modelMapper;

    public Optional<CusExpRequestVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return cusExpRequestRepository.findById(id).map(this::toVo);
    }

    public CusExpRequestVo toVo(CusExpRequest request) {
        if (request == null) return null;
        return CusExpRequestVo.builder()
            .id(request.getId())
            .no(request.getNo())
            .status(request.getStatus())
            .build();
    }

    public CusExpRequestDto toDto(CusExpRequest request) {
        if (request == null) return null;
        var goods = cusExpRequestGoodRepository.findByCusExpRequestId(request.getId());
        var companyId = request.getCompany() != null ? request.getCompany().getId() : null;
        var invoiceNos = request.getInvoiceNos() != null && !request.getInvoiceNos().isEmpty() ? new ArrayList<>(request.getInvoiceNos()) : null;
        return new CusExpRequestDto()
            .setId(request.getId())
            .setVersion(request.getVersion())
            .setNo(request.getNo() != null ? request.getNo().toString() : null)
            .setInvoiceNos(invoiceNos)
            .setCompanyId(companyId)
            .setCompanyVo(Optional.ofNullable(companyId).flatMap(companyRepository::findById).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setExchangeRate(request.getExchangeRate())
            .setCusExpDecId(request.getCusExpDecId())
            .setStatus(request.getStatus() != null ? request.getStatus().name() : null)
            .setGoods(goods.stream().map(this::toGoodDto).toList())
            .setCreateAt(request.getCreateAt())
            .setUpdateAt(request.getUpdateAt());
    }

    public CusExpRequestGoodDto toGoodDto(CusExpRequestGood good) {
        if (good == null) return null;
        var customerId = good.getCustomer() != null ? good.getCustomer().getId() : null;
        var factoryId = good.getFactory() != null ? good.getFactory().getId() : null;
        return new CusExpRequestGoodDto()
            .setId(good.getId())
            .setBulkShipmentId(good.getBulkShipmentId())
            .setElementSeq(good.getElementSeq())
            .setCustomerId(customerId)
            .setCustomerVo(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setCustomsCompany(good.getCustomsCompany())
            .setDomesticSource(good.getDomesticSource())
            .setWarehouseNo(good.getWarehouseNo())
            .setFactoryId(factoryId)
            .setFactoryVo(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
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
