package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseTestingFeeReportDto;
import com.motiveschina.erp.application.model.dto.PurchaseTestingFeeReportItemDto;
import com.motiveschina.erp.application.model.query.PurchaseTestingFeeReportQuery;
import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.framework.core.Specifications;
import jakarta.persistence.criteria.Join;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseTestingFeeReportService {

    private final OtherFeeRepository otherFeeRepository;
    private final DingDeptRepository dingDeptRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;

    @Transactional(readOnly = true)
    public PurchaseTestingFeeReportDto query(PurchaseTestingFeeReportQuery query) {
        var spec = Specifications.query(OtherFee.class)
            .and(query.getPaymentMonthStart() != null, (root, q, b) -> {
                Join<OtherFee, PaymentRequest> paymentJoin = root.join("paymentRequest");
                LocalDateTime startOfMonth = LocalDateTime.parse(query.getPaymentMonthStart() + "-01T00:00:00");
                return b.greaterThanOrEqualTo(paymentJoin.get("paidAt"), startOfMonth);
            })
            .and(query.getPaymentMonthEnd() != null, (root, q, b) -> {
                Join<OtherFee, PaymentRequest> paymentJoin = root.join("paymentRequest");
                YearMonth yearMonth = YearMonth.parse(query.getPaymentMonthEnd());
                LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);
                return b.lessThanOrEqualTo(paymentJoin.get("paidAt"), endOfMonth);
            })
            .and((root, q, b) -> b.equal(root.get("isPaid"), true))
            .and(query.getDeptId() != null, (root, q, b) -> b.equal(root.get("deptId"), query.getDeptId()))
            .and(query.getOwnedCustomerId() != null, (root, q, b) -> b.equal(root.get("ownedCustomerId"), query.getOwnedCustomerId()))
            .and(query.getSupplierId() != null, (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(query.getFeeType() != null, (root, q, b) -> b.equal(root.get("feeType"), query.getFeeType()))
            .getSpec();

        List<OtherFee> fees = otherFeeRepository.findAll(spec);

        fees = fees.stream()
            .filter(fee -> fee.getFeeType() != null && 
                (fee.getFeeType() == FeeType.GARMENT_TESTING_FEE || 
                 fee.getFeeType() == FeeType.FABRIC_TESTING_FEE || 
                 fee.getFeeType() == FeeType.ACCESSORY_TESTING_FEE))
            .collect(Collectors.toList());

        Map<String, Map<String, Map<String, Map<String, Map<String, List<OtherFee>>>>>> groupedData = fees.stream()
            .collect(Collectors.groupingBy(
                fee -> getPaymentMonth(fee),
                Collectors.groupingBy(
                    fee -> getDeptName(fee.getDeptId()),
                    Collectors.groupingBy(
                        fee -> getCustomerName(fee.getOwnedCustomerId()),
                        Collectors.groupingBy(
                            fee -> getSupplierName(fee.getSupplier() != null ? fee.getSupplier().getId() : null),
                            Collectors.groupingBy(
                                fee -> fee.getCurrency() != null ? fee.getCurrency() : "UNKNOWN"
                            )
                        )
                    )
                )
            ));

        List<PurchaseTestingFeeReportItemDto> items = new ArrayList<>();
        for (var paymentMonthEntry : groupedData.entrySet()) {
            for (var deptEntry : paymentMonthEntry.getValue().entrySet()) {
                for (var customerEntry : deptEntry.getValue().entrySet()) {
                    for (var supplierEntry : customerEntry.getValue().entrySet()) {
                        for (var currencyEntry : supplierEntry.getValue().entrySet()) {
                            var item = assembleItem(
                                paymentMonthEntry.getKey(),
                                deptEntry.getKey(),
                                customerEntry.getKey(),
                                supplierEntry.getKey(),
                                currencyEntry.getKey(),
                                currencyEntry.getValue()
                            );
                            items.add(item);
                        }
                    }
                }
            }
        }

        Map<String, BigDecimal> summaryByCurrency = calculateSummary(fees);

        var dto = new PurchaseTestingFeeReportDto();
        dto.setItems(items);
        dto.setSummaryByCurrency(summaryByCurrency);
        dto.setSupplierSummary(calculateSupplierSummary(fees));
        return dto;
    }

    private PurchaseTestingFeeReportItemDto assembleItem(String paymentMonth, String deptName, String customerName, String supplierName, String currency, List<OtherFee> fees) {
        var item = new PurchaseTestingFeeReportItemDto();
        item.setPaymentMonth(paymentMonth);
        item.setDeptName(deptName);
        item.setCustomerName(customerName);
        item.setSupplierName(supplierName);
        item.setCurrency(currency);

        if (!fees.isEmpty()) {
            item.setDeptId(fees.get(0).getDeptId());
            item.setCustomerId(fees.get(0).getOwnedCustomerId());
            item.setSupplierId(fees.get(0).getSupplier() != null ? fees.get(0).getSupplier().getId() : null);
        }

        BigDecimal garmentTestingFee = BigDecimal.ZERO;
        BigDecimal fabricTestingFee = BigDecimal.ZERO;
        BigDecimal accessoryTestingFee = BigDecimal.ZERO;

        for (OtherFee fee : fees) {
            BigDecimal amount = fee.getAmount() != null ? fee.getAmount() : BigDecimal.ZERO;

            if (fee.getFeeType() == FeeType.GARMENT_TESTING_FEE) {
                garmentTestingFee = garmentTestingFee.add(amount);
            } else if (fee.getFeeType() == FeeType.FABRIC_TESTING_FEE) {
                fabricTestingFee = fabricTestingFee.add(amount);
            } else if (fee.getFeeType() == FeeType.ACCESSORY_TESTING_FEE) {
                accessoryTestingFee = accessoryTestingFee.add(amount);
            }
        }

        item.setGarmentTestingFee(garmentTestingFee);
        item.setFabricTestingFee(fabricTestingFee);
        item.setAccessoryTestingFee(accessoryTestingFee);
        item.setTotal(garmentTestingFee.add(fabricTestingFee).add(accessoryTestingFee));

        return item;
    }

    private Map<String, BigDecimal> calculateSummary(List<OtherFee> fees) {
        Map<String, BigDecimal> summaryByCurrency = new HashMap<>();
        for (OtherFee fee : fees) {
            String currency = fee.getCurrency() != null ? fee.getCurrency() : "UNKNOWN";
            BigDecimal amount = fee.getAmount() != null ? fee.getAmount() : BigDecimal.ZERO;
            summaryByCurrency.merge(currency, amount, BigDecimal::add);
        }
        return summaryByCurrency;
    }

    private String getDeptName(Long deptId) {
        if (deptId == null) return "未知部门";
        return dingDeptRepository.findByDeptId(deptId)
            .map(dept -> dept.getName())
            .orElse("未知部门");
    }

    private String getCustomerName(Long customerId) {
        if (customerId == null) return "未知客户";
        return customerRepository.findById(customerId)
            .map(customer -> customer.getShortName() != null ? customer.getShortName() : customer.getName())
            .orElse("未知客户");
    }

    private String getSupplierName(Long supplierId) {
        if (supplierId == null) return "未知供应商";
        return supplierRepository.findById(supplierId)
            .map(supplier -> supplier.getShortName() != null ? supplier.getShortName() : supplier.getName())
            .orElse("未知供应商");
    }

    private String getPaymentMonth(OtherFee fee) {
        if (fee.getPaymentRequest() == null || fee.getPaymentRequest().getPaidAt() == null) {
            return "未知月份";
        }
        LocalDateTime paidAt = fee.getPaymentRequest().getPaidAt();
        return String.format("%d-%02d", paidAt.getYear(), paidAt.getMonthValue());
    }

    private List<PurchaseTestingFeeReportDto.SupplierSummaryItem> calculateSupplierSummary(List<OtherFee> fees) {
        Map<String, Map<String, BigDecimal>> supplierCurrencyAmounts = new HashMap<>();
        
        for (OtherFee fee : fees) {
            String supplierName = getSupplierName(fee.getSupplier() != null ? fee.getSupplier().getId() : null);
            String currency = fee.getCurrency() != null ? fee.getCurrency() : "UNKNOWN";
            BigDecimal amount = fee.getAmount() != null ? fee.getAmount() : BigDecimal.ZERO;
            
            supplierCurrencyAmounts
                .computeIfAbsent(supplierName, k -> new HashMap<>())
                .merge(currency, amount, BigDecimal::add);
        }
        
        Map<String, BigDecimal> totalByCurrency = calculateSummary(fees);
        
        List<PurchaseTestingFeeReportDto.SupplierSummaryItem> result = new ArrayList<>();
        for (var supplierEntry : supplierCurrencyAmounts.entrySet()) {
            for (var currencyEntry : supplierEntry.getValue().entrySet()) {
                PurchaseTestingFeeReportDto.SupplierSummaryItem item = new PurchaseTestingFeeReportDto.SupplierSummaryItem();
                item.setSupplierName(supplierEntry.getKey());
                item.setCurrency(currencyEntry.getKey());
                item.setTotalAmount(currencyEntry.getValue());
                
                BigDecimal allTotal = totalByCurrency.getOrDefault(currencyEntry.getKey(), BigDecimal.ZERO);
                if (allTotal.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal percentage = currencyEntry.getValue()
                        .multiply(new BigDecimal("100"))
                        .divide(allTotal, 2, RoundingMode.HALF_UP);
                    item.setPercentage(percentage);
                } else {
                    item.setPercentage(BigDecimal.ZERO);
                }
                
                result.add(item);
            }
        }
        
        for (var currencyEntry : totalByCurrency.entrySet()) {
            PurchaseTestingFeeReportDto.SupplierSummaryItem totalItem = new PurchaseTestingFeeReportDto.SupplierSummaryItem();
            totalItem.setSupplierName("合计");
            totalItem.setCurrency(currencyEntry.getKey());
            totalItem.setTotalAmount(currencyEntry.getValue());
            totalItem.setPercentage(new BigDecimal("100.00"));
            result.add(totalItem);
        }
        
        return result;
    }

}