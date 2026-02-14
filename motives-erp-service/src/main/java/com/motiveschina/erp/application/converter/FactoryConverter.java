package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactoryConverter {

    private final FactoryRepository factoryRepository;

    public Optional<FactoryDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return factoryRepository.findById(id).map(this::toDto);
    }

    public FactoryDto toDto(Factory factory) {
        if (factory == null) {
            return null;
        }
        return FactoryDto.builder()
            .id(factory.getId())
            .version(factory.getVersion())
            .name(factory.getName())
            .nameEn(factory.getNameEn())
            .shortName(factory.getShortName())
            .code(factory.getCode())
            .address(factory.getAddress())
            .addressEn(factory.getAddressEn())
            .paymentTerm(factory.getPaymentTerm())
            .paymentMethod(factory.getPaymentMethod())
            .settlementCurrency(factory.getSettlementCurrency())
            .monthlyCapacity(factory.getMonthlyCapacity())
            .employeeNumber(factory.getEmployeeNumber())
            .phone(factory.getPhone())
            .hasImportExportRight(factory.getHasImportExportRight())
            .factoryType(factory.getFactoryType())
            .factoryArea(factory.getFactoryArea())
            .majorCustomers(factory.getMajorCustomers())
            .mainProductTypes(factory.getMainProductTypes())
            .auditQualificationExpiry(factory.getAuditQualificationExpiry())
            .country(factory.getCountry())
            .isOversea(factory.getIsOversea())
            .canProcessTradeManual(factory.getCanProcessTradeManual())
            .isSampleFactory(factory.getIsSampleFactory())
            .canAcceptFullGarmentInvoice(factory.getCanAcceptFullGarmentInvoice())
            .fullGarmentInvoiceRemark(factory.getFullGarmentInvoiceRemark())
            .legalRepresentative(factory.getLegalRepresentative())
            .taxNumber(factory.getTaxNumber())
            .legalRepresentativePhone(factory.getLegalRepresentativePhone())
            .productionContact(factory.getProductionContact())
            .productionContactPhone(factory.getProductionContactPhone())
            .productionContactEmail(factory.getProductionContactEmail())
            .warehouseContact(factory.getWarehouseContact())
            .warehouseContactPhone(factory.getWarehouseContactPhone())
            .warehouseContactEmail(factory.getWarehouseContactEmail())
            .remark(factory.getRemark())
            .evaluationResult(factory.getEvaluationResult())
            .bank(factory.getBank())
            .bankAddress(factory.getBankAddress())
            .bankAccount(factory.getBankAccount())
            .swiftCode(factory.getSwiftCode())
            .status(factory.getStatus())
            .build();
    }

    public Optional<com.motiveschina.erp.application.model.vo.FactoryVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return factoryRepository.findById(id).map(this::toVo);
    }

    public com.motiveschina.erp.application.model.vo.FactoryVo toVo(Factory factory) {
        if (factory == null) {
            return null;
        }
        return com.motiveschina.erp.application.model.vo.FactoryVo.builder()
            .id(factory.getId())
            .name(factory.getName())
            .code(factory.getCode())
            .shortName(factory.getShortName())
            .build();
    }
}
