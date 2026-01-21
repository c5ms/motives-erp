package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.FactoryV2Dto;
import com.motiveschina.erp.domain.common.partnerv2.FactoryV2;
import com.motiveschina.erp.domain.common.partnerv2.FactoryV2Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactoryV2Converter {

    private final FactoryV2Repository factoryV2Repository;

    public Optional<FactoryV2Dto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return factoryV2Repository.findById(id).map(this::toDto);
    }

    public FactoryV2Dto toDto(FactoryV2 factory) {
        if (factory == null) {
            return null;
        }
        return FactoryV2Dto.builder()
            .id(factory.getId())
            .version(factory.getVersion())
            .name(factory.getName())
            .nameEn(factory.getNameEn())
            .shortName(factory.getShortName())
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
}
