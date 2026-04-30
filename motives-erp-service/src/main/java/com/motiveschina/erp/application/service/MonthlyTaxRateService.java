package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.TaxRateMaintainCommand;
import com.motiveschina.erp.application.model.dto.MonthlyTaxRateCountryDto;
import com.motiveschina.erp.application.model.dto.MonthlyTaxRateSummaryDto;
import com.motiveschina.erp.application.model.dto.TaxRateDto;
import com.motiveschina.erp.application.model.vo.RecalculateResult;
import com.motiveschina.erp.application.model.vo.TaxRateMaintainResult;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.sys.tax.*;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MonthlyTaxRateService {

    private final MonthlyTaxRateRepository monthlyTaxRateRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final TaxRateProvider taxRateProvider;

    @Transactional(rollbackFor = Exception.class)
    public TaxRateMaintainResult maintain(TaxRateMaintainCommand command) {
        AssertionUtils.must(command.getCountry() != null && !command.getCountry().isEmpty(), "国家不能为空");
        AssertionUtils.must(command.getEffectiveDate() != null, "生效日期不能为空");
        AssertionUtils.must(command.getExpiryDate() != null, "失效日期不能为空");
        AssertionUtils.must(command.getExpiryDate().compareTo(command.getEffectiveDate()) >= 0, "失效日期必须大于等于生效日期");
        AssertionUtils.must(command.getRates() != null && !command.getRates().isEmpty(), "税率列表不能为空");

        for (TaxRateMaintainCommand.TaxRateItem item : command.getRates()) {
            AssertionUtils.must(item.getTaxType() != null && !item.getTaxType().isEmpty(), "税种名称不能为空");
            AssertionUtils.must(item.getRate() != null && item.getRate().compareTo(BigDecimal.ZERO) >= 0, "税率必须大于等于0");
        }

        Optional<MonthlyTaxRate> existingOpt = findExistingByCountryAndDateRange(
            command.getCountry(), command.getEffectiveDate(), command.getExpiryDate()
        );

        BigDecimal oldTotalRate = existingOpt.map(MonthlyTaxRate::getTotalRate).orElse(BigDecimal.ZERO);
        BigDecimal newTotalRate = command.getRates().stream()
            .map(TaxRateMaintainCommand.TaxRateItem::getRate)
            .filter(r -> r != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        MonthlyTaxRate savedRate;
        if (existingOpt.isPresent()) {
            MonthlyTaxRate existing = existingOpt.get();
            existing.setRemark(command.getRemark());
            existing.setRates(command.getRates().stream().map(item -> {
                TaxRateItem ri = new TaxRateItem();
                ri.setTaxType(item.getTaxType());
                ri.setRate(item.getRate());
                return ri;
            }).collect(Collectors.toList()));
            existing.validate();
            monthlyTaxRateRepository.save(existing);
            savedRate = existing;
        } else {
            List<MonthlyTaxRate> overlapping = monthlyTaxRateRepository.findOverlappingByCountryAndDateRange(
                command.getCountry(), null,
                command.getEffectiveDate(), command.getExpiryDate()
            );
            AssertionUtils.must(overlapping.isEmpty(), "该国家在指定时间段内已存在税率配置，时间段不可重叠");

            MonthlyTaxRate rate = new MonthlyTaxRate();
            rate.setCountry(command.getCountry());
            rate.setEffectiveDate(command.getEffectiveDate());
            rate.setExpiryDate(command.getExpiryDate());
            rate.setRemark(command.getRemark());
            rate.setRates(command.getRates().stream().map(item -> {
                TaxRateItem ri = new TaxRateItem();
                ri.setTaxType(item.getTaxType());
                ri.setRate(item.getRate());
                return ri;
            }).collect(Collectors.toList()));
            rate.validate();
            monthlyTaxRateRepository.save(rate);
            savedRate = rate;
        }

        RecalculateResult result = recalculateAffectedDeliveryRequests(savedRate, oldTotalRate, newTotalRate);

        MonthlyTaxRateCountryDto dto = getByCountryAndDateRange(command.getCountry(), command.getEffectiveDate(), command.getExpiryDate());

        String message = null;
        if (result.draftRecalculatedCount > 0 || !result.affectedEffectiveRequests.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("税率配置已保存，总税率从 ").append(oldTotalRate.multiply(BigDecimal.valueOf(100)))
              .append("% 变为 ").append(newTotalRate.multiply(BigDecimal.valueOf(100))).append("%。\n");
            if (result.draftRecalculatedCount > 0) {
                sb.append("已自动重新计算 ").append(result.draftRecalculatedCount).append(" 个草稿出运委托的税率、税金。\n");
            }
            if (!result.affectedEffectiveRequests.isEmpty()) {
                sb.append("以下已生效出运委托的税率、税金已与新配置不一致：\n");
                sb.append(String.join("、", result.affectedEffectiveRequests));
            }
            message = sb.toString();
        }

        return new TaxRateMaintainResult(
            dto,
            !result.affectedEffectiveRequests.isEmpty(),
            message,
            result.draftRecalculatedCount,
            result.affectedEffectiveRequests
        );
    }

    private RecalculateResult recalculateAffectedDeliveryRequests(MonthlyTaxRate rate, BigDecimal oldTotalRate, BigDecimal newTotalRate) {
        RecalculateResult result = new RecalculateResult();

        if (oldTotalRate.compareTo(newTotalRate) == 0) {
            return result;
        }

        String country = rate.getCountry();
        LocalDate effectiveDate = rate.getEffectiveDate();
        LocalDate expiryDate = rate.getExpiryDate();

        Specification<DeliveryRequest> spec = Specifications.query(DeliveryRequest.class)
            .and(StringUtils.isNotBlank(country), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.portOfDestination), country))
            .and((root, q, b) -> b.greaterThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), effectiveDate))
            .and((root, q, b) -> b.lessThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), expiryDate))
            .getSpec();

        List<DeliveryRequest> affectedRequests = deliveryRequestRepository.findAll(spec);

        for (DeliveryRequest request : affectedRequests) {
            var taxRates = taxRateProvider.findAll(request.getShipDate(), country);
            var taxRateList = TaxRateList.of(taxRates);
            var totalRate = taxRateList.getTotalRate();

            if (request.getStatus() == DeliveryRequestStatus.DRAFT) {
                recalculateBulkShipments(request.getId(), taxRateList, totalRate);
                recalculateMaterialShipments(request.getId(), taxRateList, totalRate);
                result.draftRecalculatedCount++;
            } else {
                result.affectedEffectiveRequests.add(request.getNo() != null ? request.getNo().toString() : "ID:" + request.getId());
            }
        }

        return result;
    }

    private void recalculateBulkShipments(Long requestId, TaxRateList taxRateList, BigDecimal totalRate) {
        var bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        for (var shipment : bulkShipments) {
            shipment.setCustomsTaxRate(totalRate);
            if (shipment.getClearanceUnitPrice() != null && shipment.getShipQuantity() != null && shipment.getShipQuantity() > 0) {
                var taxAmount = taxRateList.calculateTaxAmount(
                    shipment.getClearanceUnitPrice(),
                    BigDecimal.valueOf(shipment.getShipQuantity())
                );
                shipment.setCustomsTaxAmount(taxAmount);
            }
            bulkShipmentRepository.save(shipment);
        }
    }

    private void recalculateMaterialShipments(Long requestId, TaxRateList taxRateList, BigDecimal totalRate) {
        var materialShipments = materialShipmentRepository.findByDeliveryRequestId(requestId);
        for (var shipment : materialShipments) {
            shipment.setCustomsTaxRate(totalRate);
            if (shipment.getClearanceUnitPrice() != null && shipment.getShipQuantity() != null) {
                var taxAmount = taxRateList.calculateTaxAmount(
                    shipment.getClearanceUnitPrice(),
                    shipment.getShipQuantity()
                );
                shipment.setCustomsTaxAmount(taxAmount);
            }
            materialShipmentRepository.save(shipment);
        }
    }

    private Optional<MonthlyTaxRate> findExistingByCountryAndDateRange(String country, LocalDate effectiveDate, LocalDate expiryDate) {
        Specification<MonthlyTaxRate> spec = Specifications.query(MonthlyTaxRate.class)
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.country), country))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDate))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.expiryDate), expiryDate))
            .getSpec();
        return monthlyTaxRateRepository.findOne(spec);
    }

    @Transactional(readOnly = true)
    public MonthlyTaxRateCountryDto getByCountryAndDateRange(String country, LocalDate effectiveDate, LocalDate expiryDate) {
        Specification<MonthlyTaxRate> spec = Specifications.query(MonthlyTaxRate.class)
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.country), country))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDate))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.expiryDate), expiryDate))
            .getSpec();

        Optional<MonthlyTaxRate> opt = monthlyTaxRateRepository.findOne(spec);
        if (opt.isEmpty()) {
            MonthlyTaxRateCountryDto dto = new MonthlyTaxRateCountryDto();
            dto.setCountry(country);
            dto.setEffectiveDate(effectiveDate);
            dto.setExpiryDate(expiryDate);
            return dto;
        }

        MonthlyTaxRate entity = opt.get();
        MonthlyTaxRateCountryDto dto = new MonthlyTaxRateCountryDto();
        dto.setCountry(entity.getCountry());
        dto.setEffectiveDate(entity.getEffectiveDate());
        dto.setExpiryDate(entity.getExpiryDate());
        dto.setRemark(entity.getRemark());

        for (TaxRateItem item : entity.getRates()) {
            TaxRateDto line = new TaxRateDto();
            line.setTaxType(item.getTaxType());
            line.setRate(item.getRate());
            dto.getRates().add(line);
        }

        return dto;
    }

    @Transactional(readOnly = true)
    public Page<MonthlyTaxRateSummaryDto> listSummaries(String country, LocalDate effectiveDateFrom, LocalDate effectiveDateTo, Pageable pageable) {
        Specification<MonthlyTaxRate> spec = Specifications.query(MonthlyTaxRate.class)
            .and(country != null && !country.isEmpty(), (root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.country), country))
            .and(effectiveDateFrom != null, (root, q, b) -> b.greaterThanOrEqualTo(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDateFrom))
            .and(effectiveDateTo != null, (root, q, b) -> b.lessThanOrEqualTo(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDateTo))
            .getSpec();

        List<MonthlyTaxRate> all = monthlyTaxRateRepository.findAll(spec,
            Sort.by(Sort.Order.desc(MonthlyTaxRate.Fields.effectiveDate), Sort.Order.asc(MonthlyTaxRate.Fields.country)));

        List<MonthlyTaxRateSummaryDto> summaries = all.stream().map(entity -> {
            BigDecimal totalRate = entity.getTotalRate();
            return new MonthlyTaxRateSummaryDto(
                entity.getCountry(),
                entity.getEffectiveDate(),
                entity.getExpiryDate(),
                entity.getRates() != null ? entity.getRates().size() : 0,
                totalRate,
                entity.getRemark()
            );
        }).collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int total = summaries.size();
        if (start >= total) {
            return new PageImpl<>(List.of(), pageable, total);
        }
        int end = Math.min(start + pageable.getPageSize(), total);
        return new PageImpl<>(summaries.subList(start, end), pageable, total);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByCountryAndDateRange(String country, LocalDate effectiveDate, LocalDate expiryDate) {
        Specification<MonthlyTaxRate> spec = Specifications.query(MonthlyTaxRate.class)
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.country), country))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDate))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.expiryDate), expiryDate))
            .getSpec();
        Optional<MonthlyTaxRate> opt = monthlyTaxRateRepository.findOne(spec);
        opt.ifPresent(monthlyTaxRateRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<TaxRateDto> findByCountryAndDate(String country, LocalDate date) {
        Optional<MonthlyTaxRate> opt = monthlyTaxRateRepository.findByCountryAndEffectiveDate(country, date);
        if (opt.isEmpty()) return List.of();

        MonthlyTaxRate entity = opt.get();
        return entity.getRates().stream().map(item -> {
            TaxRateDto dto = new TaxRateDto();
            dto.setTaxType(item.getTaxType());
            dto.setRate(item.getRate());
            return dto;
        }).toList();
    }
}