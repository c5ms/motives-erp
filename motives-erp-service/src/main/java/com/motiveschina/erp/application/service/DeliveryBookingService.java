package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.*;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.LedgerManager;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.model.command.*;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.DeliveryBookingQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.customer.ProfitRate;
import com.motiveschina.erp.domain.customer.ProfitRateBizType;
import com.motiveschina.erp.domain.customer.ProfitRateRepository;
import com.motiveschina.erp.domain.customs.*;
import com.motiveschina.erp.domain.delivery.booking.*;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.core.FeeAllocationMethod;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.Currency;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.domain.sys.tax.TaxRate;
import com.motiveschina.erp.domain.sys.tax.TaxRateList;
import com.motiveschina.erp.domain.sys.tax.TaxRateProvider;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.ExcelUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DeliveryBookingService {

    private final DeliveryBookingRepository deliveryBookingRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final DeliveryBookingFileRepository deliveryBookingFileRepository;
    private final LedgerManager ledgerManager;
    private final ProductionManager productionManager;
    private final DeliveryBookingConverter deliveryBookingConverter;
    private final DeliveryBookingFileConverter deliveryBookingFileConverter;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ForwarderRepository forwarderRepository;
    private final MaterialPurchaseShipmentConverter materialPurchaseShipmentConverter;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final CusDeclareHeadRepository cusDeclareHeadRepository;
    private final CusDeclareGoodRepository cusDeclareGoodRepository;
    private final CompanyConverter companyConverter;
    private final DeclarationElementRepository declarationElementRepository;
    private final StyleRepository styleRepository;
    private final MaterialRepository materialRepository;
    private final DictionaryReader dictionaryReader;
    private final DeliveryBookingFeeAllocationRepository feeAllocationRepository;
    private final DeliveryBookingFeeAllocationConverter feeAllocationConverter;
    private final DeclarationElementConverter declarationElementConverter;
    private final CusDeclareGoodConverter cusDeclareGoodConverter;
    private final ProfitRateRepository profitRateRepository;
    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;
    private final PriceCalculator priceCalculator;
    private final TaxRateProvider taxRateProvider;


    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto create(DeliveryBookingCreateCommand command) {
        var booking = new DeliveryBooking();
        booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_BOOKING));
        booking.setCustomer(customerRepository.require(command.getCustomerId()));
        booking.setGoodType(command.getGoodType() != null ? command.getGoodType() : DeliveryGoodType.BULK);
        booking.setTradeMode(command.getTradeMode() != null ? command.getTradeMode() : DeliveryTradeMode.EXPORT);
        booking.setRemark(null);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto save(DeliveryBookingDto dto) {
        var booking = Optional.ofNullable(dto.getId()).map(deliveryBookingRepository::require).orElseGet(DeliveryBooking::new);
        if (booking.isNew()) {
            booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_BOOKING));
        } else {
            AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "已生效的订舱不允许修改");
        }
        booking.setCustomer(customerRepository.require(dto.getCustomerId()));
        booking.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        booking.setSellers(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        booking.setGoodType(dto.getGoodType());
        booking.setTradeMode(dto.getTradeMode());
        booking.setFeeAllocationMethod(dto.getFeeAllocationMethod());
        booking.setRemark(dto.getRemark());
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public Page<DeliveryBookingDto> query(DeliveryBookingQuery query, Pageable pageable) {
        var spec = Specifications.query(DeliveryBooking.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo().trim() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get("goodType"), query.getGoodType()))
            .and(Objects.nonNull(query.getTradeMode()), (root, q, b) -> b.equal(root.get("tradeMode"), query.getTradeMode()))
            .and(Objects.nonNull(query.getCreateAtStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(Objects.nonNull(query.getCreateAtEnd()), (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> {
                var sub = Objects.requireNonNull(q).subquery(Long.class);
                var subRoot = sub.from(DeliveryRequest.class);
                sub.select(subRoot.get("id"));
                sub.where(b.equal(subRoot.get("deliveryBookingId"), root.get("id")),
                    b.like(subRoot.get("invoiceNo"), "%" + query.getInvoiceNo().trim() + "%"));
                return b.exists(sub);
            })
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var subBulk = Objects.requireNonNull(q).subquery(Long.class);
                var rootBulk = subBulk.from(BulkShipment.class);
                subBulk.select(rootBulk.get("id"));
                subBulk.where(b.equal(rootBulk.get("deliveryBookingId"), root.get("id")),
                    b.like(rootBulk.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                return b.exists(subBulk);
            })
            .getSpec();
        var page = deliveryBookingRepository.findAll(spec, pageable);
        return page.map(deliveryBookingConverter::toDto);
    }

    /** 订舱单据列表：返回该订舱下所有类型单据（发票/箱单/合同/报关单） */
    @Transactional(readOnly = true)
    public List<DeliveryBookingFileDto> listDocuments(Long bookingId) {
        var files = deliveryBookingFileRepository.findByDeliveryBookingId(bookingId);
        return files.stream()
            .map(deliveryBookingFileConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto submit(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "货运单状态无效");

        var fees = booking.getFees();
        if (fees != null && !fees.isEmpty()) {
            boolean hasFeeWithAmount = fees.stream()
                .anyMatch(f -> f.getExpectedAmount() != null && f.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0);
            if (hasFeeWithAmount) {
                var allocations = feeAllocationRepository.findByDeliveryBookingId(id);
                AssertionUtils.must(!allocations.isEmpty(), "请先执行费用分摊后再提交");
            }
        }

        if (booking.getGoodType() == DeliveryGoodType.MATERIAL && booking.getTradeMode() == DeliveryTradeMode.EXPORT) {
            validateMarkupCoefficientForOverseasBuyer(booking);
            refreshAllMaterialShipmentAdjustedAmount(booking);
        }

        // 规则：成衣类型出运订舱提交时，计算所有 BulkShipment 的单价
        if (booking.getGoodType() == DeliveryGoodType.BULK) {
            refreshAllBulkShipmentPrices(booking);
        }

        booking.setStatus(DeliveryBookingStatus.EFFECTIVE);
        deliveryBookingRepository.save(booking);

        if (booking.getGoodType() == DeliveryGoodType.MATERIAL && booking.getTradeMode() == DeliveryTradeMode.EXPORT) {
            ledgerManager.createLedgersForExport(booking);
        }

        return deliveryBookingConverter.toDto(booking);
    }

    private void validateMarkupCoefficientForOverseasBuyer(DeliveryBooking booking) {
        var buyer = booking.getBuyer();
        if (buyer == null || !Boolean.TRUE.equals(buyer.getIsOverseas())) {
            return;
        }
        var customer = booking.getCustomer();
        AssertionUtils.must(customer != null, "国外买方订舱必须指定客户");
        var businessDate = LocalDate.now();
        Optional<ProfitRate> profitRateOpt = profitRateRepository
            .findByCustomerIdAndEffectiveDateAndBizType(customer.getId(), businessDate, ProfitRateBizType.MATERIAL);
        AssertionUtils.must(profitRateOpt.isPresent(),
            "国外买方订舱必须有有效利润率配置，请先为客户「" + customer.getName() + "」配置利润率");
        AssertionUtils.must(profitRateOpt.get().getCostRate() != null,
            "客户「" + customer.getName() + "」的利润率配置不完整，成本率不能为空");
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto revoke(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.EFFECTIVE, "货运单状态无效");

        if (booking.getGoodType() == DeliveryGoodType.MATERIAL && booking.getTradeMode() == DeliveryTradeMode.EXPORT) {
            ledgerManager.deleteLedgersForExport(booking);
        }

        booking.setStatus(DeliveryBookingStatus.DRAFT);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态的订舱可以删除");
        onBookingDetached(id);
        deliveryBookingRepository.delete(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto addDeliveryRequests(Long bookingId, List<Long> deliveryRequestIds) {
        var booking = deliveryBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可添加出运委托");
        if (CollectionUtils.isEmpty(deliveryRequestIds)) {
            return deliveryBookingConverter.toDto(deliveryBookingRepository.require(bookingId));
        }
        var existingRequestIds = deliveryRequestRepository.findByDeliveryBookingId(bookingId).stream()
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();

        // 批量添加校验：本次选择的委托卖方必须一致，并且与订舱卖方一致
        var candidateRequests = deliveryRequestIds.stream()
            .filter(Objects::nonNull)
            .filter(id -> !existingRequestIds.contains(id))
            .map(id -> deliveryRequestRepository.findById(id).orElse(null))
            .filter(Objects::nonNull)
            .filter(r -> r.getStatus() == DeliveryRequestStatus.PENDING)
            .filter(r -> r.getCustomer() != null && booking.getCustomer() != null
                && Objects.equals(r.getCustomer().getId(), booking.getCustomer().getId()))
            .filter(r -> Objects.equals(r.getGoodType(), booking.getGoodType()))
            .toList();

        var distinctSellerCompanyIds = candidateRequests.stream()
            .map(this::resolveSellerCompanyIdFromRequestStrict)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (distinctSellerCompanyIds.size() > 1) {
            AssertionUtils.must(false, "本次选择的出运委托涉及多个卖方公司抬头（不一致），请先拆分选择：" + companyNames(distinctSellerCompanyIds));
        }
        if (booking.getSellers() != null && !distinctSellerCompanyIds.isEmpty()
            && !Objects.equals(booking.getSellers().getId(), distinctSellerCompanyIds.get(0))) {
            AssertionUtils.must(false,
                "该订舱涉及多个卖方公司抬头：当前订舱卖方为「" + booking.getSellers().getName()
                    + "」，本次选择卖方为「" + companyName(distinctSellerCompanyIds.get(0))
                    + "」。请检查并拆分订舱/委托后再添加。");
        }
        if (booking.getSellers() == null && distinctSellerCompanyIds.size() == 1) {
            booking.setSellers(companyRepository.require(distinctSellerCompanyIds.get(0)));
        }

        for (Long requestId : deliveryRequestIds) {
            if (requestId == null || existingRequestIds.contains(requestId)) continue;
            var request = deliveryRequestRepository.findById(requestId).orElse(null);
            if (request == null || request.getStatus() != DeliveryRequestStatus.PENDING) continue;
            if (request.getCustomer() == null || booking.getCustomer() == null
                || !Objects.equals(request.getCustomer().getId(), booking.getCustomer().getId())) continue;
            AssertionUtils.must(Objects.equals(request.getGoodType(), booking.getGoodType()), "货物类型与订舱不一致");

            // 卖方初始值/一致性校验：已在循环前完成批量校验，这里仅保证单条委托本身卖方可解析（多公司会抛异常）
            resolveSellerCompanyIdFromRequestStrict(request);

            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(requestId)) {
                ship.setDeliveryBookingId(bookingId);
                bulkShipmentRepository.save(ship);
            }
            if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
                updateMaterialShipmentAdjustedAmount(booking, requestId);
            }
            request.assignTo(bookingId);
            deliveryRequestRepository.save(request);
        }
        deliveryBookingRepository.save(booking);
        recalcAggregation(bookingId);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.findById(bookingId).orElseThrow());
    }

    private void updateMaterialShipmentAdjustedAmount(DeliveryBooking booking, Long requestId) {
        var buyer = booking.getBuyer();
        if (buyer == null || !Boolean.TRUE.equals(buyer.getIsOverseas())) {
            return;
        }
        var customer = booking.getCustomer();
        if (customer == null) {
            return;
        }
        var businessDate = LocalDate.now();
        var profitRateOpt = profitRateRepository
            .findByCustomerIdAndEffectiveDateAndBizType(customer.getId(), businessDate, ProfitRateBizType.MATERIAL);
        if (profitRateOpt.isEmpty()) {
            return;
        }
        var profitRate = profitRateOpt.get();
        var shipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId);
        List<MaterialPurchaseShipment> updateList = new ArrayList<>();
        for (var shipment : shipments) {
            if (shipment.getTotalAmount() != null && profitRate.getCostRate() != null) {
                var adjustedAmount = shipment.getTotalAmount()
                    .divide(profitRate.getCostRate(), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                shipment.setAdjustedAmount(adjustedAmount);
                shipment.setProfitRateId(profitRate.getId());
                updateList.add(shipment);
            }
        }
        materialPurchaseShipmentRepository.saveAll(updateList);
    }

    private void refreshAllMaterialShipmentAdjustedAmount(DeliveryBooking booking) {
        var buyer = booking.getBuyer();
        if (buyer == null || !Boolean.TRUE.equals(buyer.getIsOverseas())) {
            return;
        }
        var customer = booking.getCustomer();
        if (customer == null) {
            return;
        }
        var businessDate = LocalDate.now();
        var profitRateOpt = profitRateRepository
            .findByCustomerIdAndEffectiveDateAndBizType(customer.getId(), businessDate, ProfitRateBizType.MATERIAL);
        if (profitRateOpt.isEmpty()) {
            return;
        }
        var profitRate = profitRateOpt.get();
        if (profitRate.getCostRate() == null) {
            return;
        }

        YearMonth ym = YearMonth.now();
        var cnyRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(
            ym.getYear(), ym.getMonthValue(), Currency.CNY);
        BigDecimal currentCnyRate = cnyRateOpt.map(MonthlyExchangeRate::getRate).orElse(null);

        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        var shipments = materialPurchaseShipmentRepository.findByDeliveryRequestIdIn(requests.stream().map(DeliveryRequest::getId).toList());

        // 规则：获取税率配置
        var firstRequest = requests.stream().findFirst().orElse(null);
        var shipDate = firstRequest != null ? firstRequest.getShipDate() : null;
        var country = firstRequest != null ? firstRequest.getPortOfDestination() : null;
        List<TaxRate> taxRates = (shipDate != null && StringUtils.isNotBlank(country))
            ? taxRateProvider.findAll(shipDate, country) : Collections.emptyList();
        var taxRateList = TaxRateList.of(taxRates);
        var totalRate = taxRateList.getTotalRate();

        List<MaterialPurchaseShipment> updateList = new ArrayList<>();
        for (var shipment : shipments) {
            // 规则：计算成本单价、报关单价、清关单价
            priceCalculator.calculateMaterialPurchaseShipmentPrices(shipment, profitRate);
            // 规则：计算税率、税金
            shipment.setCustomsTaxRate(totalRate);
            if (shipment.getClearanceUnitPrice() != null && shipment.getShipQuantity() != null) {
                var taxAmount = taxRateList.calculateTaxAmount(
                    shipment.getClearanceUnitPrice(),
                    shipment.getShipQuantity()
                );
                shipment.setCustomsTaxAmount(taxAmount);
            }
            if (currentCnyRate != null) {
                var storedCnyRate = shipment.getCnyExchangeRate();
                if (storedCnyRate == null || storedCnyRate.compareTo(currentCnyRate) != 0) {
                    shipment.setCnyExchangeRate(currentCnyRate);
                    updateList.add(shipment);
                }
            }

            if (shipment.getCustomsUnitPrice() != null) {
                if (!updateList.contains(shipment)){
                    updateList.add(shipment);
                }
            }
        }
        materialPurchaseShipmentRepository.saveAll(updateList);
    }

    /**
     * 刷新所有成衣出货单的单价字段
     * <p>
     * 场景：出运订舱提交时
     * <br>
     * 公式：成本单价 = 成本单存在 ? calculateBulkShipmentCostUnitPrice : calculateBulkShipmentEstimatedCostUnitPrice
     * <br>
     * 公式：报关单价 = 成本单价 / 成本率
     * <br>
     * 公式：清关单价 = 成本单价
     * </p>
     */
    private void refreshAllBulkShipmentPrices(DeliveryBooking booking) {
        var customer = booking.getCustomer();
        var businessDate = LocalDate.now();
        var profitRateOpt = profitRateRepository
            .findByCustomerIdAndEffectiveDateAndBizType(customer != null ? customer.getId() : null, businessDate, ProfitRateBizType.BULK);
        var profitRate = profitRateOpt.orElse(null);

        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        var bulkShipments = bulkShipmentRepository.findByDeliveryRequestIdIn(requests.stream().map(DeliveryRequest::getId).toList());

        // 规则：获取税率配置
        var firstRequest = requests.stream().findFirst().orElse(null);
        var shipDate = firstRequest != null ? firstRequest.getShipDate() : null;
        var country = firstRequest != null ? firstRequest.getPortOfDestination() : null;
        List<TaxRate> taxRates = (shipDate != null && StringUtils.isNotBlank(country))
            ? taxRateProvider.findAll(shipDate, country) : Collections.emptyList();
        var taxRateList = TaxRateList.of(taxRates);
        var totalRate = taxRateList.getTotalRate();

        for (var shipment : bulkShipments) {
            // 规则：计算成本单价、报关单价、清关单价
            priceCalculator.calculateBulkShipmentPrices(shipment, profitRate);
            // 规则：计算税率、税金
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

    private String companyName(Long companyId) {
        if (companyId == null) return null;
        var c = companyRepository.require(companyId);
        return c.getName() != null ? c.getName() : String.valueOf(companyId);
    }

    private String companyNames(List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) return "";
        var ids = companyIds.stream().filter(Objects::nonNull).distinct().toList();
        var map = companyRepository.findAllById(ids).stream()
            .collect(Collectors.toMap(com.motiveschina.erp.domain.sys.company.Company::getId,
                c -> c.getName() != null ? c.getName() : String.valueOf(c.getId()),
                (a, b) -> a));
        return ids.stream().map(id -> map.getOrDefault(id, String.valueOf(id))).collect(Collectors.joining("、"));
    }

    /** 添加委托用：严格解析卖方 companyId。多卖方时直接抛出提示，阻止添加。 */
    private Long resolveSellerCompanyIdFromRequestStrict(DeliveryRequest request) {
        if (request == null || request.getId() == null) return null;
        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            var companyIds = resolveSellerCompanyIdsFromRequest(request);
            if (companyIds.isEmpty()) return null;
            AssertionUtils.must(companyIds.size() == 1, "该出运委托涉及多个采购合同公司抬头（卖方不一致），请先拆分委托/订舱");
            return companyIds.get(0);
        }
        if (request.getGoodType() == DeliveryGoodType.BULK) {
            var companyIds = resolveSellerCompanyIdsFromRequest(request);
            if (companyIds.isEmpty()) return null;
            AssertionUtils.must(companyIds.size() == 1, "该出运委托涉及多个加工合同公司抬头（卖方不一致），请先拆分委托/订舱");
            return companyIds.get(0);
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto removeDeliveryRequests(Long bookingId, List<Long> requestIds) {
        if (CollectionUtils.isEmpty(requestIds)) {
            return deliveryBookingConverter.toDto(deliveryBookingRepository.require(bookingId));
        }
        for (Long requestId : requestIds) {
            var request = deliveryRequestRepository.findById(requestId).orElse(null);
            if (request == null || !Objects.equals(request.getDeliveryBookingId(), bookingId)) continue;
            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(requestId)) {
                ship.setDeliveryBookingId(null);
                bulkShipmentRepository.save(ship);
            }
            request.unassign();
            deliveryRequestRepository.save(request);
        }
        recalcAggregation(bookingId);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.require(bookingId));
    }

    private void onBookingDetached(Long bookingId) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);
        for (var req : requests) {
            var reqId = req.getId();
            if (reqId == null) continue;
            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(reqId)) {
                ship.setDeliveryBookingId(null);
                bulkShipmentRepository.save(ship);
            }
            req.unassign();
            deliveryRequestRepository.save(req);
        }
    }

    private void recalcAggregation(Long bookingId) {
        var booking = deliveryBookingRepository.require(bookingId);
        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);
        booking.updateFromRequests(requests);
        // 发票号汇总：直接以订舱下的明细数据为准（避免受“订舱单据按手册分组”等逻辑影响导致遗漏）
        // - 大货：来自 BulkShipment.invoiceNo
        // - 物料：来自 DeliveryRequest.invoiceNo（物料委托的发票号口径）
        var invoiceNos = Stream.concat(
                bulkShipmentRepository.findByDeliveryBookingId(bookingId).stream()
                    .map(BulkShipment::getInvoiceNo),
                requests.stream().map(DeliveryRequest::getInvoiceNo)
            )
            .filter(no -> no != null && !no.isBlank())
            .map(String::trim)
            .distinct()
            .sorted()
            .toList();
        booking.setInvoiceNos(invoiceNos);
        deliveryBookingRepository.save(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto updateFees(Long bookingId, List<DeliveryBookingFeeDto> feeDtos) {
        var booking = deliveryBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可维护费用预计");

        // 规则：删除费用分摊记录（费用预计变更后需要重新分摊）
        for (var fee : booking.getFees()) {
            if (fee.getId() != null) {
                feeAllocationRepository.deleteByDeliveryBookingFeeId(fee.getId());
            }
        }

        if (CollectionUtils.isEmpty(feeDtos)) {
            booking.getFees().clear();
            return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
        }
        var existingMap = booking.getFees().stream()
            .filter(f -> f.getId() != null)
            .collect(Collectors.toMap(DeliveryBookingFee::getId, f -> f, (a, b) -> a));
        booking.getFees().clear();
        for (var dto : feeDtos) {
            var fee = dto.getId() != null ? existingMap.get(dto.getId()) : null;
            if (fee == null) {
                fee = new DeliveryBookingFee();
                fee.setDeliveryBooking(booking);
            }
            AssertionUtils.must(dto.getCompanyId() != null, "往来账户必填");
            AssertionUtils.must(dto.getExpectedAmount() != null && dto.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0, "预计费用必填且必须大于0");
            fee.setCompany(companyRepository.require(dto.getCompanyId()));
            fee.setForwarder(dto.getForwarderId() != null ? forwarderRepository.require(dto.getForwarderId()) : null);
            fee.setFeeType(dto.getFeeType());
            fee.setCurrency(dto.getCurrency());
            fee.setExpectedAmount(dto.getExpectedAmount());
            fee.setRemark(dto.getRemark());
            booking.getFees().add(fee);
        }
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryBookingDto> getById(Long id) {
        return deliveryBookingRepository.findById(id).map(deliveryBookingConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequestDto> listBoundDeliveryRequests(Long bookingId) {
        return deliveryRequestRepository.findByDeliveryBookingId(bookingId).stream()
            .map(r -> {
                var dto = deliveryRequestConverter.toDto(r);
                fillSellerForRequestDto(r, dto);
                return dto;
            })
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequestDto> listAvailableDeliveryRequests(Long bookingId) {
        var booking = deliveryBookingRepository.findById(bookingId).orElse(null);
        if (booking == null || booking.getCustomer() == null || booking.getGoodType() == null || booking.getTradeMode() == null) return List.of();
        var goodType = booking.getGoodType();
        var tradeMode = booking.getTradeMode();
        var requests = deliveryRequestRepository.findAvailableRequestsForBooking(booking.getCustomer().getId(), List.of(DeliveryRequestStatus.PENDING), goodType, tradeMode);
        return requests.stream().map(r -> {
                var dto = deliveryRequestConverter.toDto(r);
                fillSellerForRequestDto(r, dto);
                return dto;
            })
            .toList();
    }

    private void fillSellerForRequestDto(DeliveryRequest request, DeliveryRequestDto dto) {
        if (request == null || dto == null) return;
        var sellerCompanyIds = resolveSellerCompanyIdsFromRequest(request);
        if (sellerCompanyIds.size() != 1) return;
        var companyId = sellerCompanyIds.get(0);
        var company = companyRepository.require(companyId);
        dto.setSellerId(companyId);
        dto.setSeller(companyConverter.toVo(company));
    }

    /** 列表展示用：解析委托涉及的卖方 companyId 列表（允许多值）。 */
    private List<Long> resolveSellerCompanyIdsFromRequest(DeliveryRequest request) {
        if (request == null || request.getId() == null) return List.of();
        Long requestId = request.getId();
        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            return materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
                .map(MaterialPurchaseShipment::getContract)
                .filter(Objects::nonNull)
                .map(c -> c.getCompany() != null ? c.getCompany().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        }
        if (request.getGoodType() == DeliveryGoodType.BULK) {
            return bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
                .map(BulkShipment::getProductionSchedule)
                .filter(Objects::nonNull)
                .map(ProductionSchedule::getContract)
                .filter(Objects::nonNull)
                .map(c -> c.getCompany() != null ? c.getCompany().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        }
        return List.of();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long bookingId) {
        return bulkShipmentRepository.findByDeliveryBookingId(bookingId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseShipmentDto> listMaterialShipments(Long bookingId) {
        var requestIds = deliveryRequestRepository.findByDeliveryBookingId(bookingId).stream()
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();
        return requestIds.stream()
            .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
            .map(materialPurchaseShipmentConverter::toDto)
            .toList();
    }

    private String buildMaterialGroupKey(Long bookingId, DeliveryRequest request, MaterialPurchaseShipment shipment) {
        // 规则：物料分组键 = bookingId:MATERIAL:invoiceNo:splitLabel，同发票号+分票标注合并
        var invoiceNo = Optional.ofNullable(request.getInvoiceNo()).orElse("");
        var split = Optional.ofNullable(shipment.getSplitLabel()).orElse("");
        return bookingId + ":MATERIAL:" + invoiceNo + ":" + split;
    }

    private String buildBulkGroupKey(Long bookingId, BulkShipment shipment) {
        // 规则：成衣分组键 = bookingId:BULK:emlHeadId，同加贸手册合并
        Long emlHeadId = shipment.getEmlHead() != null ? shipment.getEmlHead().getId() : null;
        if (emlHeadId == null) {
            return null;
        }
        return bookingId + ":BULK:" + emlHeadId;
    }

    private Map<String, List<MaterialPurchaseShipment>> buildMaterialGroups(Long bookingId) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);
        var requestMap = requests.stream()
            .filter(r -> r.getId() != null)
            .collect(Collectors.toMap(DeliveryRequest::getId, Function.identity()));
        var requestIds = requestMap.keySet();
        Map<String, List<MaterialPurchaseShipment>> groups = new HashMap<>();
        for (Long rid : requestIds) {
            var req = requestMap.get(rid);
            var shipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(rid);
            for (var s : shipments) {
                if (Boolean.TRUE.equals(s.getSupplierCustoms())) {
                    continue;
                }
                var key = buildMaterialGroupKey(bookingId, req, s);
                groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
            }
        }
        return groups;
    }

    private Map<String, List<BulkShipment>> buildBulkGroups(Long bookingId) {
        var shipments = bulkShipmentRepository.findByDeliveryBookingId(bookingId);
        Map<String, List<BulkShipment>> groups = new HashMap<>();
        for (var s : shipments) {
            var key = buildBulkGroupKey(bookingId, s);
            if (key == null) continue;
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }
        return groups;
    }

    private DeliveryBookingFileDto buildFileDtoFromMaterialGroup(List<MaterialPurchaseShipment> group) {
        if (group == null || group.isEmpty()) return null;
        var first = group.get(0);
        var request = deliveryRequestRepository.require(first.getDeliveryRequestId());
        var dto = new DeliveryBookingFileDto();
        dto.setDeliveryBookingId(request.getDeliveryBookingId());
        dto.setGoodType(DeliveryGoodType.MATERIAL);
        dto.setGroupInvoiceNo(request.getInvoiceNo());
        dto.setGroupSplitLabel(first.getSplitLabel());
        dto.setGroupEmlHeadId(first.getEmlHead() != null ? first.getEmlHead().getId() : null);
        dto.setInvoiceNo(request.getInvoiceNo());
        return dto;
    }

    private DeliveryBookingFileDto buildFileDtoFromBulkGroup(List<BulkShipment> group) {
        if (group == null || group.isEmpty()) return null;
        var first = group.get(0);
        var dto = new DeliveryBookingFileDto();
        dto.setDeliveryBookingId(first.getDeliveryBookingId());
        dto.setGoodType(DeliveryGoodType.BULK);
        dto.setGroupInvoiceNo(first.getInvoiceNo());
        dto.setGroupSplitLabel(null);
        dto.setGroupEmlHeadId(first.getEmlHead() != null ? first.getEmlHead().getId() : null);
        dto.setInvoiceNo(first.getInvoiceNo());
        return dto;
    }

    private String docKey(String sourceType, String groupInvoiceNo, String groupSplitLabel, Long groupEmlHeadId) {
        return (sourceType != null ? sourceType : "") + "|"
            + (groupInvoiceNo != null ? groupInvoiceNo : "") + "|"
            + (groupSplitLabel != null ? groupSplitLabel : "") + "|"
            + (groupEmlHeadId != null ? groupEmlHeadId : 0L);
    }

    private Map<String, DeliveryBookingFile> buildFileDocMap(List<DeliveryBookingFile> docs) {
        Map<String, DeliveryBookingFile> docMap = new HashMap<>();
        for (var d : docs) {
            String sourceType = d.getGoodType() != null ? d.getGoodType().name() : null;
            docMap.put(docKey(sourceType, d.getGroupInvoiceNo(), d.getGroupSplitLabel(), d.getGroupEmlHeadId()), d);
        }
        return docMap;
    }

    /** 订舱单据生成：根据出运明细重新生成订舱发票（订舱单据）记录 ，并同步写入 CusDeclareHead/CusDeclareGood 表结构*/
    // 规则：物料订舱单据按 invoiceNo + splitLabel 分组，同组合并为一份报关单
    // 规则：成衣订舱单据按 emlHeadId（加贸手册）分组，同组合并为一份报关单
    // 规则：物料出运明细 supplierCustoms=true 时跳过（供应商自报关）
    // 规则：成衣出运明细 emlHeadId 为空时跳过（无加贸手册）
    @Transactional(rollbackFor = Exception.class)
    public List<DeliveryBookingFileDto> generateDocuments(Long bookingId) {
        var booking = deliveryBookingRepository.require(bookingId);
        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);

        // 先清理当前订舱下已有的订舱单据记录（历史 CusDeclareHead 如需级联清理，可后续补充策略）
        var existingDocs = deliveryBookingFileRepository.findByDeliveryBookingId(bookingId);
        if (!existingDocs.isEmpty()) {
            cusDeclareHeadRepository.deleteAll(existingDocs.stream().map(DeliveryBookingFile::getCusDeclareHead).toList());
            deliveryBookingFileRepository.deleteAll(existingDocs);
        }

        List<DeliveryBookingFile> saveList = new ArrayList<>();
        List<DeliveryBookingFileDto> result;
        // 按订舱货物类型生成对应单据，避免物料/大货混在一起导致数量不准确
        if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            var materialGroups = buildMaterialGroups(bookingId);
            for (var entry : materialGroups.entrySet()) {
                var group = entry.getValue();
                var dto = buildFileDtoFromMaterialGroup(group);
                if (dto == null) continue;
                var head = buildCusDeclareHeadFromMaterialGroup(booking, group, requests);
                head = cusDeclareHeadRepository.save(head);
                var entity = new DeliveryBookingFile();
                entity.setDeliveryBooking(booking);
                booking.getFiles().add(entity);
                entity.setGoodType(dto.getGoodType());
                entity.setGroupInvoiceNo(dto.getGroupInvoiceNo());
                entity.setGroupSplitLabel(dto.getGroupSplitLabel());
                entity.setGroupEmlHeadId(dto.getGroupEmlHeadId());
                entity.setInvoiceNo(dto.getInvoiceNo());
                entity.setCusDeclareHead(head);
                saveList.add(entity);
            }
        } else if (booking.getGoodType() == DeliveryGoodType.BULK) {
            var bulkGroups = buildBulkGroups(bookingId);
            for (var entry : bulkGroups.entrySet()) {
                var group = entry.getValue();
                var dto = buildFileDtoFromBulkGroup(group);
                if (dto == null) continue;
                var head = buildCusDeclareHeadFromBulkGroup(booking, group, requests);
                head = cusDeclareHeadRepository.save(head);
                var entity = new DeliveryBookingFile();
                entity.setDeliveryBooking(booking);
                booking.getFiles().add(entity);
                entity.setGoodType(dto.getGoodType());
                entity.setGroupInvoiceNo(dto.getGroupInvoiceNo());
                entity.setGroupSplitLabel(dto.getGroupSplitLabel());
                entity.setGroupEmlHeadId(dto.getGroupEmlHeadId());
                entity.setInvoiceNo(dto.getInvoiceNo());
                entity.setCusDeclareHead(head);
                saveList.add(entity);
            }
        }
        deliveryBookingFileRepository.saveAll(saveList);
        result = saveList.stream().map(deliveryBookingFileConverter::toDto).toList();
        recalcAggregation(bookingId);
        return result;
    }

    /** 从物料出运分组构建 CusDeclareHead + CusDeclareGoods（表头+表体），用于订舱单据落库 */
    private CusDeclareHead buildCusDeclareHeadFromMaterialGroup(
        DeliveryBooking booking,
        List<MaterialPurchaseShipment> group,
        List<DeliveryRequest> requests
    ) {
        if (group == null || group.isEmpty()) {
            return new CusDeclareHead();
        }
        List<MaterialExportAgg> aggs = buildMaterialExportAggs(group);
        var first = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var request = deliveryRequestRepository.require(first.getDeliveryRequestId());
        var supplier = first.getSupplier();
        var head = new CusDeclareHead();
        head.setInvNo(request.getInvoiceNo());
        head.setTradeName(supplier != null ? supplier.getName() : null);
        head.setFeeCurr(booking.getCurrency());
        head.setIeDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        if (requests != null && !requests.isEmpty()) {
            head.setGoodsPlace(requests.stream()
                .map(DeliveryRequest::getPortOfLoading)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .reduce((a, b) -> a + "/" + b)
                .orElse(null));
        }
        BigDecimal totalPack = BigDecimal.ZERO;
        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalNet = BigDecimal.ZERO;
        for (int i = 0; i < aggs.size(); i++) {
            var a = aggs.get(i);
            var s = a.first();
            var mat = s.getMaterial();
            var item = s.getReceiptItem();
            var good = new CusDeclareGood();
            good.setCusDeclareHead(head);
            good.setRegisterNo(String.valueOf(i + 1));
            good.setGdsNo(i + 1);
            good.setGdsName(mat != null ? (StringUtils.isNotBlank(mat.getInvoiceName()) ? mat.getInvoiceName() : mat.getCode()) : null);
            good.setGdsHsCode(s.getHsCode());
            good.setDeclQty(a.shipQty().compareTo(BigDecimal.ZERO) > 0 ? a.shipQty() : null);
            good.setDeclUnit(mat != null ? mat.getBaseUnit() : null);
            good.setDeclCurr(booking.getCurrency());
            good.setDeclPrice(item != null ? item.getContractUnitPrice() : null);
            good.setDeclPriceTotal(s.getTotalAmount());
            BigDecimal declUnitPrice = null;
            if (a.shipQty().compareTo(BigDecimal.ZERO) > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                declUnitPrice = a.totalAmount().divide(a.shipQty(), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else if (item != null) {
                declUnitPrice = item.getContractUnitPrice();
            }
            good.setDeclPrice(declUnitPrice);
            good.setDeclPriceTotal(a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? a.totalAmount() : null);
            good.setOriginCountry(supplier != null ? supplier.getCountry() : null);
            good.setStuff(mat != null ? mat.getComposition() : null);
            good.setGdsModelDesc(mat != null ? mat.getSpecification() : null);
            good.setMaterialId(mat != null ? mat.getId() : null);
            head.getCusDeclareGoods().add(good);
            totalPack = totalPack.add(a.shipQty());
            totalGross = totalGross.add(a.totalGross());
            totalNet = totalNet.add(a.totalNet());
        }
        head.setPackNm(totalPack.compareTo(BigDecimal.ZERO) == 0 ? null : totalPack);
        head.setGrossWet(totalGross.compareTo(BigDecimal.ZERO) == 0 ? null : totalGross);
        head.setNetWt(totalNet.compareTo(BigDecimal.ZERO) == 0 ? null : totalNet);
        return head;
    }

    /** 从大货出运分组构建 CusDeclareHead + CusDeclareGoods */
    private CusDeclareHead buildCusDeclareHeadFromBulkGroup(
        DeliveryBooking booking,
        List<BulkShipment> group,
        List<DeliveryRequest> requests
    ) {
        if (group == null || group.isEmpty()) {
            return new CusDeclareHead();
        }
        List<BulkExportAgg> aggs = buildBulkExportAggs(group);
        var first = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var factory = first.getOutboundFactory();
        var head = new CusDeclareHead();
        head.setInvNo(first.getInvoiceNo());
        head.setTradeName(factory != null ? factory.getName() : null);
        head.setFeeCurr(booking.getCurrency());
        head.setIeDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        head.setTransMode(first.getIncoterms());
        if (requests != null && !requests.isEmpty()) {
            head.setGoodsPlace(requests.stream()
                .map(DeliveryRequest::getPortOfLoading)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .reduce((a, b) -> a + "/" + b)
                .orElse(null));
        }
        BigDecimal totalPack = BigDecimal.ZERO;
        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalNet = BigDecimal.ZERO;
        for (int i = 0; i < aggs.size(); i++) {
            var a = aggs.get(i);
            var s = a.first();
            var style = s.getStyle();
            var order = s.getBulkOrder();
            var good = new CusDeclareGood();
            good.setCusDeclareHead(head);
            good.setRegisterNo(String.valueOf(i + 1));
            good.setGdsNo(i + 1);
            good.setGdsName(style != null ? (StringUtils.isNotBlank(style.getStyleDescription()) ? style.getStyleDescription() : style.getStyleName()) : null);
            good.setDeclQty(a.shipQty() > 0 ? BigDecimal.valueOf(a.shipQty()) : null);
            good.setDeclUnit(style != null ? style.getGarmentUnit() : null);
            good.setDeclCurr(booking.getCurrency());
            BigDecimal declUnitPrice = null;
            if (a.shipQty() > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                declUnitPrice = a.totalAmount().divide(BigDecimal.valueOf(a.shipQty()), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else if (order != null) {
                declUnitPrice = order.getUnitPrice();
            }
            good.setDeclPrice(declUnitPrice);
            good.setDeclPriceTotal(a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? a.totalAmount() : null);
            good.setOriginCountry(factory != null ? factory.getCountry() : null);
            good.setStyleId(style != null ? style.getId() : null);
            head.getCusDeclareGoods().add(good);
            if (a.shipQty() > 0) totalPack = totalPack.add(BigDecimal.valueOf(a.shipQty()));
            totalGross = totalGross.add(a.totalGross());
            totalNet = totalNet.add(a.totalNet());
        }
        head.setPackNm(totalPack.compareTo(BigDecimal.ZERO) == 0 ? null : totalPack);
        head.setGrossWet(totalGross.compareTo(BigDecimal.ZERO) == 0 ? null : totalGross);
        head.setNetWt(totalNet.compareTo(BigDecimal.ZERO) == 0 ? null : totalNet);
        return head;
    }

    @Transactional(readOnly = true)
    public List<DeliveryBookingFileDto> getBookingFiles(Long bookingId) {
        var materialGroups = buildMaterialGroups(bookingId);
        var bulkGroups = buildBulkGroups(bookingId);
        List<DeliveryBookingFileDto> baseList = new ArrayList<>();
        materialGroups.forEach((k, v) -> {
            var dto = buildFileDtoFromMaterialGroup(v);
            if (dto != null) {
                baseList.add(dto);
            }
        });
        bulkGroups.forEach((k, v) -> {
            var dto = buildFileDtoFromBulkGroup(v);
            if (dto != null) {
                baseList.add(dto);
            }
        });

        var docs = deliveryBookingFileRepository.findByDeliveryBookingId(bookingId);
        Map<String, DeliveryBookingFile> docMap = buildFileDocMap(docs);

        for (var dto : baseList) {
            String key = docKey(dto.getGoodType() != null ? dto.getGoodType().name() : null, dto.getGroupInvoiceNo(), dto.getGroupSplitLabel(), dto.getGroupEmlHeadId());
            var d = docMap.get(key);
            if (d != null) {
                dto.setId(d.getId());
                dto.setVersion(d.getVersion());
                dto.setCreateAt(d.getCreateAt());
                dto.setUpdateAt(d.getUpdateAt());
                dto.setRemark(d.getRemark() != null ? d.getRemark() : dto.getRemark());
            }
        }
        return baseList;
    }


    /** 按订舱发票分组获取导出用表头与表体行数据。 */
    @Transactional(readOnly = true)
    public DeliveryBookingExportContext getInvoiceExportContext(Long invoiceId) {
        DeliveryBookingFileDto dto = getInvoiceForExport(invoiceId);
        var file = deliveryBookingFileRepository.require(invoiceId);
        var booking = Objects.requireNonNull(file.getDeliveryBooking());
        Long bookingId = booking.getId();

        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);
        var requestAgg = aggregateRequestHeader(requests);

        var materialGroups = buildMaterialGroups(bookingId);
        var bulkGroups = buildBulkGroups(bookingId);

        GroupBuildResult groupResult = DeliveryGoodType.MATERIAL.equals(file.getGoodType())
            ? buildFromMaterialGroup(bookingId, file, materialGroups)
            : buildFromBulkGroup(bookingId, file, bulkGroups);

        String invoiceDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        var seller = booking.getSellers();
        var buyer = booking.getBuyer();

        var cusDeclareHead = file.getCusDeclareHead();
        var cusDeclareGoods = cusDeclareHead != null ? cusDeclareHead.getCusDeclareGoods() : null;

        List<String[]> mergedLineRows = mergeLineRowsWithDeclareGoods(
            groupResult.lineRows(),
            cusDeclareGoods,
            file.getGoodType()
        );

        return new DeliveryBookingExportContext(
            groupResult.supplierName(), invoiceDate, groupResult.supplierTaxNo(), groupResult.incoterms(), groupResult.supplierAddress(), groupResult.paymentMethod(),
            dto.getInvoiceNo(), booking.getCurrency(),
            requestAgg.shipFrom(), requestAgg.destination(), requestAgg.transportMode(),
            seller != null ? seller.getNameEn() : null,
            seller != null ? seller.getAddressEn() : null,
            seller != null ? seller.getName() : null,
            buyer != null ? buyer.getNameEn() : null,
            buyer != null ? buyer.getName() : null,
            buyer != null ? buyer.getAddressEn() : null,
            mergedLineRows,
            groupResult.packingRows(),
            groupResult.packingTotalNetWeight(),
            groupResult.packingTotalGrossWeight(),
            groupResult.packingTotalVolume(),
            groupResult.packingTotalCartonQty(),
            cusDeclareGoods != null ? cusDeclareGoods : List.of(),
            file.getGoodType()
        );
    }

    private List<String[]> mergeLineRowsWithDeclareGoods(
        List<String[]> lineRows,
        List<CusDeclareGood> cusDeclareGoods,
        DeliveryGoodType goodType
    ) {
        if (cusDeclareGoods == null || cusDeclareGoods.isEmpty()) {
            return lineRows;
        }

        Map<Long, CusDeclareGood> materialIdToGood = cusDeclareGoods.stream()
            .filter(g -> g.getMaterialId() != null)
            .collect(java.util.stream.Collectors.toMap(
                CusDeclareGood::getMaterialId,
                g -> g,
                (a, b) -> a
            ));

        Map<Long, CusDeclareGood> styleIdToGood = cusDeclareGoods.stream()
            .filter(g -> g.getStyleId() != null)
            .collect(java.util.stream.Collectors.toMap(
                CusDeclareGood::getStyleId,
                g -> g,
                (a, b) -> a
            ));

        List<String[]> result = new ArrayList<>();
        for (int i = 0; i < lineRows.size(); i++) {
            String[] line = lineRows.get(i);
            String[] newLine = Arrays.copyOf(line, line.length);

            CusDeclareGood good = null;
            if (goodType == DeliveryGoodType.MATERIAL && i < cusDeclareGoods.size()) {
                good = cusDeclareGoods.get(i);
            } else if (goodType == DeliveryGoodType.BULK && i < cusDeclareGoods.size()) {
                good = cusDeclareGoods.get(i);
            }

            if (good != null) {
                if (good.getGdsHsCode() != null && !good.getGdsHsCode().isBlank()) {
                    newLine[4] = good.getGdsHsCode();
                }
                if (good.getGdsName() != null && !good.getGdsName().isBlank()) {
                    newLine[10] = good.getGdsName();
                }
                if (good.getDeclUnit() != null && !good.getDeclUnit().isBlank()) {
                    newLine[11] = good.getDeclUnit();
                }
                if (good.getDestPlaceCode() != null && !good.getDestPlaceCode().isBlank()) {
                    newLine[12] = good.getDestPlaceCode();
                }
            }

            result.add(newLine);
        }
        return result;
    }


    private RequestHeaderAgg aggregateRequestHeader(List<DeliveryRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return new RequestHeaderAgg(null, null, null);
        }
        String shipFrom = requests.stream()
            .map(DeliveryRequest::getPortOfLoading)
            .filter(s -> s != null && !s.isBlank())
            .distinct()
            .sorted()
            .reduce((a, b) -> a + "/" + b)
            .orElse(null);
        String destination = requests.stream()
            .map(DeliveryRequest::getPortOfDestination)
            .filter(s -> s != null && !s.isBlank())
            .distinct()
            .sorted()
            .reduce((a, b) -> a + "/" + b)
            .orElse(null);
        String transportMode = requests.stream()
            .map(DeliveryRequest::getTransportType)
            .filter(Objects::nonNull)
            .map(Enum::name)
            .distinct()
            .sorted()
            .reduce((a, b) -> a + "/" + b)
            .orElse(null);
        return new RequestHeaderAgg(shipFrom, destination, transportMode);
    }


    private List<MaterialExportAgg> buildMaterialExportAggs(List<MaterialPurchaseShipment> group) {
        if (group == null || group.isEmpty()) {
            return List.of();
        }
        boolean anyItemNo = group.stream().anyMatch(s -> s.getItemNo() != null);
        List<MaterialPurchaseShipment> sorted = new ArrayList<>(group);
        if (anyItemNo) {
            sorted.sort(Comparator
                .comparing((MaterialPurchaseShipment s) -> s.getItemNo() != null ? 0 : 1)
                .thenComparing(MaterialPurchaseShipment::getItemNo, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(s -> s.getId() != null ? s.getId() : 0L));
        }
        List<MaterialExportAgg> aggs = new ArrayList<>();
        MaterialExportAgg current = null;
        for (MaterialPurchaseShipment s : sorted) {
            if (!anyItemNo || s.getItemNo() == null) {
                if (current != null) {
                    aggs.add(current);
                    current = null;
                }
                aggs.add(MaterialExportAgg.from(s));
                continue;
            }
            if (current == null) {
                current = MaterialExportAgg.from(s);
            } else if (Objects.equals(current.itemNo(), s.getItemNo())) {
                current = current.merge(s);
            } else {
                aggs.add(current);
                current = MaterialExportAgg.from(s);
            }
        }
        if (current != null) {
            aggs.add(current);
        }
        return aggs;
    }


    private List<BulkExportAgg> buildBulkExportAggs(List<BulkShipment> group) {
        if (group == null || group.isEmpty()) {
            return List.of();
        }
        boolean anyItemNo = group.stream().anyMatch(s -> s.getItemNo() != null);
        List<BulkShipment> sorted = new ArrayList<>(group);
        if (anyItemNo) {
            sorted.sort(Comparator
                .comparing((BulkShipment s) -> s.getItemNo() != null ? 0 : 1)
                .thenComparing(BulkShipment::getItemNo, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(s -> s.getId() != null ? s.getId() : 0L));
        }
        List<BulkExportAgg> aggs = new ArrayList<>();
        BulkExportAgg current = null;
        for (BulkShipment s : sorted) {
            if (!anyItemNo || s.getItemNo() == null) {
                if (current != null) {
                    aggs.add(current);
                    current = null;
                }
                aggs.add(BulkExportAgg.from(s));
                continue;
            }
            if (current == null) {
                current = BulkExportAgg.from(s);
            } else if (Objects.equals(current.itemNo(), s.getItemNo())) {
                current = current.merge(s);
            } else {
                aggs.add(current);
                current = BulkExportAgg.from(s);
            }
        }
        if (current != null) {
            aggs.add(current);
        }
        return aggs;
    }

    private GroupBuildResult buildFromMaterialGroup(Long bookingId, DeliveryBookingFile file, Map<String, List<MaterialPurchaseShipment>> materialGroups) {
        // MATERIAL 分组 key：与 buildMaterialGroupKey 一致 = bookingId + ":MATERIAL:" + invoiceNo + ":" + splitLabel
        String key = bookingId + ":MATERIAL:"
            + Optional.ofNullable(file.getGroupInvoiceNo()).orElse("")
            + ":"
            + Optional.ofNullable(file.getGroupSplitLabel()).orElse("");
        var group = materialGroups.get(key);
        if (group == null || group.isEmpty()) {
            return new GroupBuildResult(null, null, null, null, null, new ArrayList<>(), new ArrayList<>(), "", "", "", "");
        }

        List<MaterialExportAgg> aggs = buildMaterialExportAggs(group);
        var headerSrc = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var supplier = headerSrc.getSupplier();
        String supplierName = supplier != null ? supplier.getName() : null;
        String supplierTaxNo = supplier != null ? supplier.getTaxNumber() : null;
        String supplierAddress = supplier != null ? supplier.getAddress() : null;
        String incoterms = headerSrc.getIncoterms(); // 物料：从出运单回填的价格条款

        List<String[]> lineRows = new ArrayList<>();
        List<String[]> packingRows = new ArrayList<>();
        BigDecimal packingNetTotal = BigDecimal.ZERO;
        BigDecimal packingGrossTotal = BigDecimal.ZERO;
        BigDecimal packingVolumeTotal = BigDecimal.ZERO;

        for (int i = 0; i < aggs.size(); i++) {
            var a = aggs.get(i);
            var s = a.first();
            var mat = s.getMaterial();
            var item = s.getReceiptItem();
            String itemNoStr = Objects.nonNull(s.getItemNo()) ? String.valueOf(s.getItemNo()) : String.valueOf(i + 1);
            String desc = mat != null ? (StringUtils.isNotBlank(mat.getInvoiceName()) ? mat.getInvoiceName() : mat.getCode()) : "";
            String spec = mat != null ? mat.getSpecification() : null;
            String comp = mat != null ? mat.getComposition() : null;
            String hs = s.getHsCode();
            String country = supplier != null ? supplier.getCountry() : null;
            String qty = a.shipQty().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.shipQty(), 2) : null;
            String unitCode = mat != null ? mat.getBaseUnit() : null;
            String unit = getUnitLabel(unitCode);
            String unitPrice = null;
            if (a.shipQty().compareTo(BigDecimal.ZERO) > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = a.totalAmount().divide(a.shipQty(), 2, RoundingMode.HALF_UP).toPlainString();
            } else if (item != null && item.getContractUnitPrice() != null) {
                unitPrice = formatDecimal(item.getContractUnitPrice(), 2);
            }
            String total = a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.totalAmount(), 2) : null;
            String customsName = mat != null ? mat.getInvoiceName() : null;
            String domesticSource = supplier != null ? supplier.getAddress() : null;
            lineRows.add(new String[]{
                itemNoStr, desc, spec, comp, hs, country, qty, unit, unitPrice, total, customsName, unit, domesticSource
            });

            // 箱单表体：货物名称/幅宽/成分/出口数量/计量单位/净重/毛重/体积/箱数
            String width = spec;
            String netW = a.totalNet().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.totalNet(), 2) : null;
            String grossW = a.totalGross().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.totalGross(), 2) : null;
            String vol = a.totalVol().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.totalVol(), 3) : null;
            packingRows.add(new String[]{desc, width, comp, qty, unit, netW, grossW, vol, null});
            packingNetTotal = packingNetTotal.add(a.totalNet());
            packingGrossTotal = packingGrossTotal.add(a.totalGross());
            packingVolumeTotal = packingVolumeTotal.add(a.totalVol());
        }

        return new GroupBuildResult(
            supplierName,
            supplierTaxNo,
            incoterms,
            supplierAddress,
            null,
            lineRows,
            packingRows,
            formatDecimal(packingNetTotal, 2),
            formatDecimal(packingGrossTotal, 2),
            formatDecimal(packingVolumeTotal, 3),
            ""
        );
    }

    private GroupBuildResult buildFromBulkGroup(Long bookingId, DeliveryBookingFile file, Map<String, List<BulkShipment>> bulkGroups) {
        // BULK 分组 key：与 buildBulkGroupKey 一致 = bookingId + ":BULK:" + emlHeadId
        String key = bookingId + ":BULK:" + (file.getGroupEmlHeadId() != null ? file.getGroupEmlHeadId() : "");
        var group = bulkGroups.get(key);
        if (group == null || group.isEmpty()) {
            return new GroupBuildResult(null, null, null, null, null, new ArrayList<>(), new ArrayList<>(), "", "", "", "");
        }

        List<BulkExportAgg> bulkAggs = buildBulkExportAggs(group);
        var headerBulk = bulkAggs.isEmpty() ? group.get(0) : bulkAggs.get(0).first();
        var factory = headerBulk.getOutboundFactory();
        String supplierName = factory != null ? factory.getName() : null;
        String supplierTaxNo = factory != null ? factory.getTaxNumber() : null;
        String supplierAddress = factory != null ? factory.getAddress() : null;
        String incoterms = headerBulk.getIncoterms();
        String paymentMethod = headerBulk.getPaymentMethod();

        List<String[]> lineRows = new ArrayList<>();
        List<String[]> packingRows = new ArrayList<>();
        BigDecimal packingNetTotal = BigDecimal.ZERO;
        BigDecimal packingGrossTotal = BigDecimal.ZERO;
        BigDecimal packingVolumeTotal = BigDecimal.ZERO;
        BigDecimal packingCartonTotal = BigDecimal.ZERO;

        for (int i = 0; i < bulkAggs.size(); i++) {
            var a = bulkAggs.get(i);
            var s = a.first();
            var style = s.getStyle();
            var order = s.getBulkOrder();
            String itemNoStr = Objects.nonNull(s.getItemNo()) ? String.valueOf(s.getItemNo()) : String.valueOf(i + 1);
            String desc = style != null ? (StringUtils.isNotBlank(style.getStyleDescription()) ? style.getStyleDescription() : style.getStyleName()) : "";
            String unitCode = style != null ? style.getGarmentUnit() : null;
            String unit = getUnitLabel(unitCode);
            String qty = a.shipQty() > 0 ? String.valueOf(a.shipQty()) : null;
            String unitPrice = null;
            if (a.shipQty() > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = a.totalAmount().divide(BigDecimal.valueOf(a.shipQty()), 2, RoundingMode.HALF_UP).toPlainString();
            } else if (order != null && order.getUnitPrice() != null) {
                unitPrice = formatDecimal(order.getUnitPrice(), 2);
            }
            String total = a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.totalAmount(), 2) : null;
            lineRows.add(new String[]{
                itemNoStr, desc, "", "", "", factory != null ? factory.getCountry() : null, qty, unit, unitPrice, total, desc, unit, factory != null ? factory.getAddress() : null
            });

            // 箱单表体：货物名称/幅宽/成分/出口数量/计量单位/净重/毛重/体积/箱数
            String netW = a.totalNet().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.totalNet(), 2) : null;
            String grossW = a.totalGross().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.totalGross(), 2) : null;
            String vol = a.totalVol().compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(a.totalVol(), 3) : null;
            String cartons = a.cartonQty() > 0 ? String.valueOf(a.cartonQty()) : null;
            packingRows.add(new String[]{desc, null, null, qty, unit, netW, grossW, vol, cartons});
            packingNetTotal = packingNetTotal.add(a.totalNet());
            packingGrossTotal = packingGrossTotal.add(a.totalGross());
            packingVolumeTotal = packingVolumeTotal.add(a.totalVol());
            if (a.cartonQty() > 0) packingCartonTotal = packingCartonTotal.add(BigDecimal.valueOf(a.cartonQty()));
        }

        return new GroupBuildResult(
            supplierName,
            supplierTaxNo,
            incoterms,
            supplierAddress,
            paymentMethod,
            lineRows,
            packingRows,
            formatDecimal(packingNetTotal, 2),
            formatDecimal(packingGrossTotal, 2),
            formatDecimal(packingVolumeTotal, 3),
            formatDecimal(packingCartonTotal, 0)
        );
    }

    /** 校验并在内存中生成发票 Excel，返回字节数组。根据报关模式和业务类型选择模板。 */
    @Transactional(readOnly = true)
    public byte[] buildInvoiceExcelBytes(Long invoiceId, DeliveryTradeMode tradeMode) throws IOException {
        DeliveryBookingExportContext ctx = getInvoiceExportContext(invoiceId);

        String templatePath = getTemplatePath(tradeMode, ctx.goodType());

        try (var templateStream = getClass().getResourceAsStream(templatePath)) {
            if (templateStream == null) {
                throw new IllegalStateException("未找到模板：" + templatePath);
            }
            try (Workbook workbook = ExcelUtils.readWorkbook(templateStream)) {
                if (tradeMode == DeliveryTradeMode.IMPORT) {
                    fillImportInvoiceSheet(ctx, workbook.getSheet("发票"));
                    fillImportPackingSheet(ctx, workbook.getSheet("箱单"));
                    fillImportContractSheet(ctx, workbook.getSheet("合同"));
                } else if (ctx.goodType() == DeliveryGoodType.BULK) {
                    fillBulkInvoiceSheet(ctx, workbook.getSheet("发票"));
                    fillBulkPackingSheet(ctx, workbook.getSheet("箱单"));
                    fillBulkContractSheet(ctx, workbook.getSheet("合同"));
                } else {
                    fillInvoiceSheet(ctx, workbook.getSheet("发票"));
                    fillPackingSheet(ctx, workbook.getSheet("箱单"));
                    fillContractSheet(ctx, workbook.getSheet("合同"));
                }
                fillDeclareSheet(ctx, workbook.getSheet("报关单"));
                fillDeclarationElementSheet(ctx, workbook.getSheet("申报要素"), tradeMode, ctx.goodType());

                var baos = new ByteArrayOutputStream();
                workbook.write(baos);
                return baos.toByteArray();
            }
        }
    }

    private String getTemplatePath(DeliveryTradeMode tradeMode, DeliveryGoodType goodType) {
        if (tradeMode == DeliveryTradeMode.IMPORT) {
            return "/templates/customs/DeliveryBookingMaterialImport.xlsx";
        } else {
            if (goodType == DeliveryGoodType.BULK) {
                return "/templates/customs/DeliveryBookingBulkExport.xlsx";
            }
            return "/templates/customs/DeliveryBookingMaterialExport.xlsx";
        }
    }

    private void fillInvoiceSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 0, 0, ctx.sellerNameEn());     // A1: 卖方英文名
        setCellValue(sheet, 1, 0, ctx.sellerAddressEn());  // A2: 卖方地址

        setCellValue(sheet, 3, 2, ctx.supplierName());     // C4: Importer Name
        setCellValue(sheet, 3, 6, ctx.invoiceDate());      // G4: Date
        setCellValue(sheet, 4, 2, ctx.supplierTaxNo());    // C5: Importer's TIN
        setCellValue(sheet, 4, 8, ctx.incoterms());        // I5: Terms of Sale
        setCellValue(sheet, 5, 2, ctx.supplierAddress());  // C6: Importer's Full address
        setCellValue(sheet, 6, 7, ctx.paymentMethod());    // H7: Terms of payment
        setCellValue(sheet, 7, 2, ctx.invoiceNo());        // C8: Invoice No and Date
        setCellValue(sheet, 7, 7, ctx.currency());         // H8: Invoice Currency
        setCellValue(sheet, 8, 6, ctx.buyerNameEn());      // G9: Buyer
        setCellValue(sheet, 10, 2, ctx.shipFrom());        // C11: Place of Consignment
        setCellValue(sheet, 10, 4, ctx.destination());     // E11: Final Destination
        setCellValue(sheet, 10, 9, ctx.transportMode());   // J11: Mode of Shipment

        int bodyStartRow = 15;
        writeTableRows(sheet, bodyStartRow, 0, ctx.lineRows(), 32, null);

        var totalAmount = sumLine(ctx.lineRows(), 9);
        setCellValue(sheet, 54, 9, formatDecimal(totalAmount, 2));
    }

    private void fillPackingSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 0, 1, ctx.sellerNameEn());     // B1: 卖方英文名
        setCellValue(sheet, 1, 1, ctx.sellerAddressEn());  // B2: 卖方地址
        setCellValue(sheet, 3, 2, ctx.supplierName());     // C4: Importer Name
        setCellValue(sheet, 4, 8, ctx.incoterms());        // I5: Terms of Sale
        setCellValue(sheet, 5, 2, ctx.supplierAddress());  // C6: Importer's Full address
        setCellValue(sheet, 6, 7, ctx.paymentMethod());    // H7: Terms of payment
        setCellValue(sheet, 7, 2, ctx.invoiceNo());        // C8: Invoice No and Date
        setCellValue(sheet, 7, 7, ctx.currency());         // H8: Invoice Currency
        setCellValue(sheet, 8, 6, ctx.buyerNameEn());      // G9: Buyer

        // Place of Consignment :CN  Final Desitination: US  Mode of Shipment:SEA_FREIGHT
        setCellValue(sheet, 10, 1, "Place of Consignment :" + ctx.shipFrom() + "  Final Desitination: " + ctx.destination() + "  Mode of Shipment:" + ctx.transportMode());        // C11: Place of Consignment

        int bodyStartRow = 14;

        for (int i = 0; i < ctx.packingRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.packingRows().get(i);
            String[] invoiceLine = i < ctx.lineRows().size() ? ctx.lineRows().get(i) : null;
            String idx = getIdxFromLine(invoiceLine, 0, i + 1);
            setCellValue(row, 0, idx);
            for (int c = 0; c < line.length && c < 9; c++) {
                setCellValue(row, 1 + c, line[c]);
            }
        }

        setCellValue(sheet, 46, 6, ctx.packingTotalNetWeight());
        setCellValue(sheet, 46, 7, ctx.packingTotalGrossWeight());
        setCellValue(sheet, 46, 8, ctx.packingTotalVolume());
        setCellValue(sheet, 46, 9, ctx.packingTotalCartonQty());

        setCellValue(sheet, 48, 2, ctx.supplierName());
        setCellValue(sheet, 49, 2, ctx.supplierAddress());
        setCellValue(sheet, 50, 2, ctx.packingTotalNetWeight());
        setCellValue(sheet, 51, 2, ctx.packingTotalGrossWeight());
        setCellValue(sheet, 53, 2, ctx.packingTotalVolume());
        setCellValue(sheet, 52, 2, ctx.packingTotalCartonQty());
    }

    private void fillContractSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 2, 2, ctx.invoiceNo());        // B3: CONTRACT NO.
        setCellValue(sheet, 2, 5, ctx.invoiceDate());      // E3: Date
        setCellValue(sheet, 3, 2, ctx.sellerNameEn());     // C4: SELLERS
        setCellValue(sheet, 4, 2, ctx.buyerNameEn());      // C5: BUYER
        setCellValue(sheet, 9, 4, ctx.incoterms());

        int bodyStartRow = 11;

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            String idx = getIdxFromLine(line, 0, i + 1);
            setCellValue(row, 0, idx);
            setCellValue(row, 1, getLineValueOrEmpty(line, 1));
            setCellValue(row, 2, getLineValue(line, 6));
            setCellValue(row, 3, getLineValue(line, 7));
            setCellValue(row, 4, getLineValue(line, 8));
            setCellValue(row, 5, getLineValue(line, 9));
        }

        var contractTotalAmount = sumLine(ctx.lineRows(), 9);
        setCellValue(sheet, 44, 5, formatDecimal(contractTotalAmount, 2));
        setCellValue(sheet, 46, 2, ctx.incoterms());     // B1: 卖方英文名
        setCellValue(sheet, 48, 2, ctx.shipFrom());     // C4: Importer Name
        setCellValue(sheet, 49, 2, ctx.destination());
        setCellValue(sheet, 53, 1, ctx.sellerNameEn());
        setCellValue(sheet, 53, 4, ctx.buyerNameEn());
    }

    private void fillBulkInvoiceSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 3, 0, ctx.sellerNameEn());     // A4: Shipper
        setCellValue(sheet, 3, 3, ctx.invoiceNo());        // D4: Invoice No
        setCellValue(sheet, 3, 6, ctx.invoiceDate());      // G4: Date
        setCellValue(sheet, 4, 0, ctx.sellerAddressEn());  // A5: Shipper address
        setCellValue(sheet, 5, 4, ctx.invoiceNo());        // E6: 合同号
        setCellValue(sheet, 7, 0, ctx.buyerNameEn());      // A8: Buyer
        setCellValue(sheet, 7, 3, ctx.buyerNameEn());      // D8: Consignee
        setCellValue(sheet, 11, 0, ctx.shipFrom());        // A12: Port of Loading
        setCellValue(sheet, 11, 2, ctx.destination());     // C12: Port of Destination
        setCellValue(sheet, 13, 0, ctx.transportMode());   // A14: Vessel Name
        setCellValue(sheet, 13, 2, ctx.paymentMethod());   // C14: Payment Term
        setCellValue(sheet, 15, 0, ctx.invoiceDate());     // A16: ON BOARD DATE
        setCellValue(sheet, 17, 4, ctx.incoterms());

        int bodyStartRow = 18;
        int bodyEndRow = 18;
        for (int i = 0; i < ctx.lineRows().size(); i++) {
            int currentRow = bodyStartRow + i + 1;
            Row row = getOrCreateRow(sheet, currentRow);
            String[] line = ctx.lineRows().get(i);
            String idx = getIdxFromLine(line, 0, i + 1);
            setCellValue(row, 0, idx + "、");
            setCellValue(row, 1, getLineValueOrEmpty(line, 10));
            setCellValue(row, 3, getLineValue(line, 6));
            setCellValue(row, 4, getLineValue(line, 7));
            setCellValue(row, 5, getLineValue(line, 8));
            setCellValue(row, 6, getLineValue(line, 9));

            Row detailRow1 = getOrCreateRow(sheet, currentRow + 1);
            setCellValue(detailRow1, 1, getLineValue(line, 3));

            Row detailRow2 = getOrCreateRow(sheet, currentRow + 2);
            setCellValue(detailRow2, 1, "PO:" + getLineValue(line, 2));

            Row detailRow3 = getOrCreateRow(sheet, currentRow + 3);
            setCellValue(detailRow3, 1, "BRAND: " + getLineValueOrEmpty(line, 1));

            bodyStartRow = currentRow + 3;
            if (i == ctx.lineRows().size() - 1){
                bodyEndRow = currentRow + 3;
            }
        }

        var totalQty = sumLine(ctx.lineRows(), 6);
        var totalAmount = sumLine(ctx.lineRows(), 9);
        setCellValue(sheet, bodyEndRow + 2, 1, "Total");
        setCellValue(sheet, bodyEndRow + 2, 3, formatDecimal(totalQty, 2));
        setCellValue(sheet, bodyEndRow + 2, 6, formatDecimal(totalAmount, 2));
    }

    private void fillBulkPackingSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 3, 0, ctx.sellerNameEn());     // A4: Shipper
        setCellValue(sheet, 3, 3, ctx.invoiceNo());        // D4: Invoice No
        setCellValue(sheet, 3, 6, ctx.invoiceDate());      // G4: Date
        setCellValue(sheet, 7, 0, ctx.buyerNameEn());      // A8: Buyer
        setCellValue(sheet, 7, 3, ctx.buyerNameEn());      // D8: Consignee
        setCellValue(sheet, 11, 0, ctx.shipFrom());        // A12: Port of loading
        setCellValue(sheet, 11, 2, ctx.destination());     // C12: Port of Destination
        setCellValue(sheet, 13, 0, ctx.transportMode());   // A14: Vessel Name
        setCellValue(sheet, 13, 2, ctx.paymentMethod());   // C14: Payment Term
        setCellValue(sheet, 15, 0, ctx.invoiceDate());     // A16: ON BOARD DATE
        setCellValue(sheet, 17, 4, ctx.incoterms());

        int bodyStartRow = 18;
        int bodyEndRow = 18;

        for (int i = 0; i < ctx.packingRows().size(); i++) {
            int currentRow = bodyStartRow + i + 1;
            Row row = getOrCreateRow(sheet, currentRow);
            String[] line = ctx.packingRows().get(i);
            String[] invoiceLine = ctx.lineRows().get(i);
            String idx = getIdxFromLine(invoiceLine, 0, i + 1);
            setCellValue(row, 0, idx + "、");
            setCellValue(row, 1, getLineValueOrEmpty(invoiceLine, 10));
            setCellValue(row, 3, getLineValueOrEmpty(line, 3));
            setCellValue(row, 5, getLineValueOrEmpty(line, 5));
            setCellValue(row, 6, getLineValueOrEmpty(line, 6));

            Row detailRow1 = getOrCreateRow(sheet, currentRow + 1);
            setCellValue(detailRow1, 1, getLineValueOrEmpty(invoiceLine, 3));

            Row detailRow2 = getOrCreateRow(sheet, currentRow + 2);
            setCellValue(detailRow2, 1, "PO:" + getLineValueOrEmpty(line, 2));

            Row detailRow3 = getOrCreateRow(sheet, currentRow + 3);
            setCellValue(detailRow3, 1, "BRAND: " + getLineValueOrEmpty(invoiceLine, 1));
            bodyStartRow = currentRow + 3;
            if (i == ctx.lineRows().size() - 1){
                bodyEndRow = currentRow + 3;
            }
        }


        var totalQty = sumLine(ctx.lineRows(), 6);
        setCellValue(sheet, bodyEndRow + 2, 1, "Total");
        setCellValue(sheet, bodyEndRow + 2, 3, formatDecimal(totalQty, 2));
        setCellValue(sheet, bodyEndRow + 2, 5, ctx.packingTotalNetWeight());
        setCellValue(sheet, bodyEndRow + 2, 6, ctx.packingTotalGrossWeight());

        setCellValue(sheet, bodyEndRow + 4, 1, "Q.TTL:");
        setCellValue(sheet, bodyEndRow + 5, 1, "G.TTL:  GW:");
        setCellValue(sheet, bodyEndRow + 5, 2, ctx.packingTotalGrossWeight());
        setCellValue(sheet, bodyEndRow + 6, 1, " NW:");
        setCellValue(sheet, bodyEndRow + 6, 2, ctx.packingTotalNetWeight());
    }

    private void fillBulkContractSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 1, 6, ctx.invoiceNo());        // G2: NO.
        setCellValue(sheet, 2, 6, ctx.invoiceDate());      // G3: DATE
        setCellValue(sheet, 2, 2, ctx.sellerNameCn());
        setCellValue(sheet, 3, 2, ctx.sellerNameEn());
        setCellValue(sheet, 4, 2, ctx.sellerAddressEn());
        setCellValue(sheet, 6, 2, ctx.buyerNameEn());      // C7: BUYERS

        int bodyStartRow = 11;

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            setCellValue(row, 1, getLineValueOrEmpty(line, 10));
            setCellValue(row, 2, getLineValue(line, 2));
            setCellValue(row, 3, getLineValue(line, 6));
            setCellValue(row, 4, getLineValue(line, 7));
            setCellValue(row, 5, getLineValue(line, 8));
            setCellValue(row, 7, getLineValue(line, 9));
        }

        var totalQty = sumLine(ctx.lineRows(), 6);
        var totalAmount = sumLine(ctx.lineRows(), 9);
        int totalRow = bodyStartRow + ctx.lineRows().size() + 1;
        setCellValue(sheet, totalRow, 1, "TOTAL");
        setCellValue(sheet, totalRow, 3, formatDecimal(totalQty, 0));
        setCellValue(sheet, totalRow, 4, "PCS");
        setCellValue(sheet, totalRow, 7, formatDecimal(totalAmount, 2));

        setCellValue(sheet, totalRow + 3, 1, "(5)TIME OF SHIPMENT,LOADING PORT & DESTINATION:");
        setCellValue(sheet, totalRow + 4, 1, "    FROM " + ctx.shipFrom() + " TO "+ ctx.destination() +" FROM ");
        setCellValue(sheet, totalRow + 5, 1, "(6)INSURANCE:");
        setCellValue(sheet, totalRow + 5, 4, "TO BE EFFECTED BY THE BUYER.");
        setCellValue(sheet, totalRow + 6, 1, "(7)TERMS OF PAYMENT:");
        setCellValue(sheet, totalRow + 6, 4, ctx.paymentMethod());
        setCellValue(sheet, totalRow + 7, 1, "(8)TERMS OF PRICE:");
        setCellValue(sheet, totalRow + 7, 4, ctx.incoterms());
        setCellValue(sheet, totalRow + 9, 1, "SELLERS：");
        setCellValue(sheet, totalRow + 9, 4, "BUYERS:");
        setCellValue(sheet, totalRow + 10, 1, ctx.sellerNameEn());
        setCellValue(sheet, totalRow + 10, 4, ctx.buyerNameEn());
    }

    private void fillDeclareSheet(DeliveryBookingExportContext ctx, Sheet declareSheet) {
        if (declareSheet == null) return;

        // 表头（0-based）
        setCellValue(declareSheet, 5, 4, ctx.transportMode());             // E6
        setCellValue(declareSheet, 9, 0, ctx.invoiceNo());                 // A10
        setCellValue(declareSheet, 9, 4, ctx.shipFrom());                  // E10（贸易国：当前用起运港/发货地点聚合口径）
        setCellValue(declareSheet, 9, 6, ctx.destination());               // G10（运抵国：当前用目的港/最终目的地聚合口径）
        setCellValue(declareSheet, 11, 4, ctx.packingTotalCartonQty());    // E12
        setCellValue(declareSheet, 11, 5, ctx.packingTotalGrossWeight());  // F12
        setCellValue(declareSheet, 11, 6, ctx.packingTotalNetWeight());    // G12
        setCellValue(declareSheet, 11, 9, ctx.incoterms());                // J12（成交方式）

        // 表体预留行：Excel 19~31（共 13 行），数据从第 19 行开始写入（0-based 18）
        int bodyStartRow = 18;
        int reservedCount = 13;
        shiftFixedAreaIfOverflow(declareSheet, bodyStartRow, reservedCount, ctx.lineRows().size());

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(declareSheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            String idx = getIdxFromLine(line, 0, i + 1);
            setCellValue(row, 0, idx);
            setCellValue(row, 1, getLineValue(line, 4));
            setCellValue(row, 3, getLineValue(line, 1));
            setCellValue(row, 6, getLineValue(line, 6));
            setCellValue(row, 7, getLineValue(line, 7));
            setCellValue(row, 8, getLineValue(line, 8));
            setCellValue(row, 9, getLineValue(line, 9));
            setCellValue(row, 10, ctx.currency());
            setCellValue(row, 11, getLineValue(line, 5));
            setCellValue(row, 12, ctx.destination());
            setCellValue(row, 14, getLineValue(line, 12));
            setCellValue(row, 17, null);
            setCellValue(row, 18, getLineValue(line, 3));
        }
    }

    private void fillImportInvoiceSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 2, 1, ctx.sellerNameEn());     // B3: Shipper/Exporter
        setCellValue(sheet, 2, 6, ctx.invoiceNo());        // G3: No. & date invoice
        setCellValue(sheet, 2, 10, ctx.invoiceDate());     // K3: 日期
        setCellValue(sheet, 3, 1, ctx.sellerAddressEn());
        setCellValue(sheet, 7, 1, ctx.buyerNameEn());      // B8: To Applicant
        setCellValue(sheet, 8, 1, ctx.buyerAddressEn());
        setCellValue(sheet, 16, 1, ctx.shipFrom());        // B17: Port of loading
        setCellValue(sheet, 16, 4, ctx.destination());     // E17: Port of discharge
        setCellValue(sheet, 18, 1, null);                  // B19: Vessel/Voyage no.
        setCellValue(sheet, 18, 4, LocalDate.now().plusDays(19).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));                  // E19: Sailing on or about

        int bodyStartRow = 22;

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            String idx = getIdxFromLine(line, 0, i + 1);
            setCellValue(row, 2, idx);
            setCellValue(row, 3, getLineValueOrEmpty(line, 1));
            setCellValue(row, 7, getLineValue(line, 6));
            setCellValue(row, 9, getLineValue(line, 8));
            setCellValue(row, 10, getLineValue(line, 9));
        }

        var totalQty = sumLine(ctx.lineRows(), 6);
        var totalAmount = sumLine(ctx.lineRows(), 9);
        int sumIdx = 22 + ctx.lineRows().size() + 1;
        setCellValue(sheet, sumIdx, 3, "TTL:");
        setCellValue(sheet, sumIdx, 7, formatDecimal(totalQty, 0));
        setCellValue(sheet, sumIdx, 10, formatDecimal(totalAmount, 2));
    }

    private void fillImportPackingSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;
        setCellValue(sheet, 2, 1, ctx.sellerNameEn());     // B3: Shipper/Exporter
        setCellValue(sheet, 2, 6, ctx.invoiceNo());        // G3: No. & date invoice
        setCellValue(sheet, 2, 10, ctx.invoiceDate());     // K3: 日期
        setCellValue(sheet, 3, 1, ctx.sellerAddressEn());
        setCellValue(sheet, 7, 1, ctx.buyerNameEn());      // B8: To Applicant
        setCellValue(sheet, 8, 1, ctx.buyerAddressEn());
        setCellValue(sheet, 16, 1, ctx.shipFrom());        // B17: Port of loading
        setCellValue(sheet, 16, 4, ctx.destination());     // E17: Port of discharge
        setCellValue(sheet, 18, 1, null);                  // B19: Vessel/Voyage no.
        setCellValue(sheet, 18, 4, LocalDate.now().plusDays(19).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));                  // E19: Sailing on or about

        int bodyStartRow = 22;

        for (int i = 0; i < ctx.packingRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.packingRows().get(i);
            String[] invoiceLine = i < ctx.lineRows().size() ? ctx.lineRows().get(i) : null;
            String idx = getIdxFromLine(invoiceLine, 0, i + 1);
            setCellValue(row, 2, idx);
            setCellValue(row, 3, getLineValueOrEmpty(line, 0));
            setCellValue(row, 4, getLineValueOrEmpty(line, 1));
            setCellValue(row, 5, getLineValueOrEmpty(line, 2));
            setCellValue(row, 7, getLineValue(line, 3));
            setCellValue(row, 8, getLineValue(line, 4));
            setCellValue(row, 9, getLineValue(line, 5));
            setCellValue(row, 11, getLineValue(line, 6));
        }

        var totalQty = sumLine(ctx.packingRows(), 3);
        var totalNetWeight = sumLine(ctx.packingRows(), 5);
        var totalGrossWeight = sumLine(ctx.packingRows(), 6);
        int sumIdx = 22 + ctx.lineRows().size() + 1;
        setCellValue(sheet, sumIdx, 3, "TTL:");
        setCellValue(sheet, sumIdx, 7, formatDecimal(totalQty, 0));
        setCellValue(sheet, sumIdx, 9, formatDecimal(totalNetWeight, 2));
        setCellValue(sheet, sumIdx, 11, formatDecimal(totalGrossWeight, 2));
    }

    private void fillImportContractSheet(DeliveryBookingExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 3, 3, ctx.invoiceNo());        // D4: 合同编号
        setCellValue(sheet, 3, 10, ctx.invoiceDate());     // K4: 日期
        setCellValue(sheet, 5, 2, ctx.sellerNameEn());
        setCellValue(sheet, 5, 7, ctx.buyerNameCn());
        setCellValue(sheet, 7, 2, ctx.sellerNameEn());
        setCellValue(sheet, 9, 3, ctx.buyerNameEn());

        int bodyStartRow = 17;
        int reservedCount = 14;
        int extra = shiftFixedAreaIfOverflow(sheet, bodyStartRow, reservedCount, ctx.lineRows().size());

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            setCellValue(row, 2, getLineValueOrEmpty(line, 1));
            setCellValue(row, 5, getLineValue(line, 6));
            setCellValue(row, 6, getLineValue(line, 7));
            setCellValue(row, 8, getLineValue(line, 8));
            setCellValue(row, 9, getLineValue(line, 9));
        }

        var contractTotalAmount = sumLine(ctx.lineRows(), 9);
        setCellValue(sheet, 32 + extra, 9, formatDecimal(contractTotalAmount, 2));
    }

    private void fillDeclarationElementSheet(DeliveryBookingExportContext ctx, Sheet sheet, DeliveryTradeMode tradeMode, DeliveryGoodType goodType) {
        if (sheet == null) return;

        var goods = ctx.cusDeclareGoods();
        if (goods == null || goods.isEmpty()) return;

        if (goodType == DeliveryGoodType.BULK) {
            fillBulkExportDeclarationElementSheet(sheet, goods);
        } else {
            fillMaterialDeclarationElementSheet(sheet, goods);
        }
    }

    private void fillMaterialDeclarationElementSheet(Sheet sheet, List<CusDeclareGood> goods) {
        int startRow = 3;
        for (int i = 0; i < goods.size(); i++) {
            CusDeclareGood good = goods.get(i);
            Row row = sheet.getRow(startRow + i);
            if (row == null) row = sheet.createRow(startRow + i);

            setCellValue(row, 0, String.valueOf(i + 1));
            setCellValue(row, 1, good.getGdsHsCode());
            setCellValue(row, 2, good.getGdsName());
            setCellValue(row, 3, good.getDeclarationElement());
            setCellValue(row, 4, good.getDeclUnit());
            setCellValue(row, 5, good.getDestPlaceCode());
        }
    }

    private void fillBulkExportDeclarationElementSheet(Sheet sheet, List<CusDeclareGood> goods) {
        int currentRow = 1;
        for (int i = 0; i < goods.size(); i++) {
            CusDeclareGood good = goods.get(i);

            setCellValue(sheet, currentRow, 1, "申报要素 第" + (i + 1) + "项：" + (good.getDeclQty() != null ? good.getDeclQty().intValue() : "") + "件");
            currentRow++;

            setCellValue(sheet, currentRow, 1, "HS编码:");
            setCellValue(sheet, currentRow, 2, good.getGdsHsCode());
            currentRow++;

            setCellValue(sheet, currentRow, 1, "1：中文品名：");
            setCellValue(sheet, currentRow, 2, good.getGdsName());
            currentRow++;

            String declarationElement = good.getDeclarationElement();
            if (declarationElement != null && !declarationElement.isBlank()) {
                String[] elements = declarationElement.split("\n");
                for (String s : elements) {
                    String element = s.trim();
                    if (!element.isEmpty()) {
                        setCellValue(sheet, currentRow, 1, element.split(";")[0] + ";");
                        String[] parts = element.split(";");
                        if (parts.length > 1) {
                            setCellValue(sheet, currentRow, 2, parts[1].trim());
                        }
                        currentRow++;
                    }
                }
            }

            currentRow += 2;
        }
    }

    /** 明细超出预留行时，下移固定区并返回下移行数（extra）。 */
    private int shiftFixedAreaIfOverflow(Sheet sheet, int bodyStartRow, int reservedCount, int actualCount) {
        int extra = Math.max(0, actualCount - reservedCount);
        if (extra <= 0) return 0;
        int fixedStartRow = bodyStartRow + reservedCount; // 从预留区后第一行开始视为固定区
        sheet.shiftRows(fixedStartRow, sheet.getLastRowNum(), extra, true, false);
        return extra;
    }

    /**
     * 写入表体行数据。
     *
     * @param startRow    起始行（0-based）
     * @param dataStartCol 数据起始列（0-based）
     * @param rows        行数据
     * @param maxCols     每行最多写入列数
     * @param indexCol    序号列（0-based），为空则不写序号
     */
    private void writeTableRows(Sheet sheet, int startRow, int dataStartCol, List<String[]> rows, int maxCols, Integer indexCol) {
        for (int i = 0; i < rows.size(); i++) {
            Row row = sheet.getRow(startRow + i);
            if (row == null) row = sheet.createRow(startRow + i);
            if (indexCol != null) {
                setCellValue(row, indexCol, String.valueOf(i + 1));
            }
            String[] line = rows.get(i);
            for (int c = 0; c < line.length && c < maxCols; c++) {
                setCellValue(row, dataStartCol + c, line[c]);
            }
        }
    }

    private BigDecimal sumLine(List<String[]> rows, int colIndex) {
        BigDecimal total = BigDecimal.ZERO;
        for (String[] line : rows) {
            if (line.length <= colIndex) continue;
            String v = line[colIndex];
            if (v == null || v.isBlank()) continue;
            total = total.add(new BigDecimal(v.trim()));
        }
        return total;
    }

    private void setCellValue(Sheet sheet, int rowIndex, int colIndex, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) row = sheet.createRow(rowIndex);
        setCellValue(row, colIndex, value);
    }

    private void setCellValue(Row row, int colIndex, String value) {
        Cell cell = row.getCell(colIndex);
        if (cell == null) cell = row.createCell(colIndex);
        cell.setCellValue(value != null ? value : "");
    }

    private String formatDecimal(BigDecimal value, int scale) {
        if (value == null || value.compareTo(BigDecimal.ZERO) == 0) return null;
        return value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    private String getUnitLabel(String unitCode) {
        if (unitCode == null || unitCode.isBlank()) return null;
        String label = dictionaryReader.getLabelIfExist("MaterialUnit", unitCode);
        return label != null && !label.isBlank() ? label : unitCode;
    }

    private String getLineValue(String[] line, int index) {
        if (line == null || index < 0 || index >= line.length) return null;
        return line[index];
    }

    private String getLineValueOrEmpty(String[] line, int index) {
        String value = getLineValue(line, index);
        return value != null ? value : "";
    }

    private String getIdxFromLine(String[] line, int index) {
        String idx = getLineValue(line, index);
        return idx != null && !idx.isBlank() ? idx : null;
    }

    private String getIdxFromLine(String[] line, int index, int fallbackIndex) {
        String idx = getIdxFromLine(line, index);
        return idx != null ? idx : String.valueOf(fallbackIndex);
    }

    private Row getOrCreateRow(Sheet sheet, int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        return row != null ? row : sheet.createRow(rowIndex);
    }

    /** 校验并获取导出发票数据（供其他处复用） */
    @Transactional(readOnly = true)
    public DeliveryBookingFileDto getInvoiceForExport(Long invoiceId) {
        var file = deliveryBookingFileRepository.require(invoiceId);
        var booking = file.getDeliveryBooking();
        AssertionUtils.must(booking != null, "订舱信息不存在，无法导出发票");
        Long bookingId = Objects.requireNonNull(booking).getId();
        var list = getBookingFiles(bookingId);
        DeliveryBookingFileDto dto = list.stream().filter(d -> Objects.equals(d.getGoodType(), file.getGoodType())
            && Objects.equals(d.getGroupInvoiceNo(), file.getGroupInvoiceNo())
            && Objects.equals(d.getGroupSplitLabel(), file.getGroupSplitLabel())
            && Objects.equals(d.getGroupEmlHeadId(), file.getGroupEmlHeadId()))
            .findFirst().orElse(null);
        AssertionUtils.must(dto != null, "未找到对应分组发票数据，请先生成发票或检查出运明细");
        return dto;
    }

    /** 订舱单据导出：根据报关模式选择模板，文件名「出运订舱_走货发票号.xlsx」 */
    @Transactional(readOnly = true)
    public DocumentExportResult exportDocument(Long id) throws IOException {
        var file = deliveryBookingFileRepository.require(id);
        var booking = file.getDeliveryBooking();
        AssertionUtils.must(booking != null, "订舱信息不存在，无法导出单据");

        var tradeMode = booking.getTradeMode();
        AssertionUtils.must(tradeMode != DeliveryTradeMode.NO_DECLARATION, "报关模式为不报关，无法导出单据");

        var dto = getInvoiceForExport(id);
        String invNo = dto.getInvoiceNo() != null ? dto.getInvoiceNo().trim() : String.valueOf(id);
        byte[] bytes = buildInvoiceExcelBytes(id, tradeMode);
        return new DocumentExportResult("出运订舱_" + invNo + ".xlsx", bytes);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto markBooked(Long id, DeliveryBookingMarkBookedCommand command) {
        var booking = deliveryBookingRepository.require(id);
        LocalDate bookedAt = command != null ? command.getBookedAt() : null;
        String bookingNo = command != null ? command.getBookingNo() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.EFFECTIVE, "货运单状态无效，仅已生效可标记已订舱");
        booking.setBookedAt(bookedAt != null ? bookedAt : LocalDate.now());
        booking.setBookingNo(bookingNo);
        booking.setBookingRemark(remark);
        booking.setStatus(DeliveryBookingStatus.BOOKED);
        deliveryBookingRepository.save(booking);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.BOOKED);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto markCargoReady(Long id, DeliveryBookingMarkCargoReadyCommand command) {
        var booking = deliveryBookingRepository.require(id);
        if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            var requestIds = deliveryRequestRepository.findByDeliveryBookingId(booking.getId()).stream()
                .map(DeliveryRequest::getId).filter(Objects::nonNull).toList();
            var materialShipments = requestIds.stream()
                .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
                .toList();
            for (MaterialPurchaseShipment m : materialShipments) {
                AssertionUtils.must(Boolean.TRUE.equals(m.getIsStocked()), "有物料出运未到仓");
            }
        } else {
            var shipments = bulkShipmentRepository.findByDeliveryBookingId(booking.getId());
            for (BulkShipment shipment : shipments) {
                AssertionUtils.must(shipment.getStatus() == BulkShipmentStatus.EFFECTIVE, "有货物未走货");
            }
        }
        LocalDate cargoReadyAt = command != null ? command.getCargoReadyAt() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.BOOKED, "货运单状态无效，仅已订舱可标记已齐货");
        booking.setCargoReadyAt(cargoReadyAt != null ? cargoReadyAt : LocalDate.now());
        booking.setCargoReadyRemark(remark);
        booking.setStatus(DeliveryBookingStatus.CARGO_READY);
        deliveryBookingRepository.save(booking);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.CARGO_READY);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto markShipped(Long id, DeliveryBookingMarkShippedCommand command) {
        var booking = deliveryBookingRepository.require(id);
        LocalDate shippedAt = command != null ? command.getShippedAt() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.CARGO_READY, "货运单状态无效，仅已齐货可标记已出运");
        booking.setShippedAt(shippedAt != null ? shippedAt : LocalDate.now());
        booking.setShippedRemark(remark);
        booking.setStatus(DeliveryBookingStatus.SHIPPED);
        deliveryBookingRepository.save(booking);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.SHIPPED);
        if (booking.getGoodType() == DeliveryGoodType.BULK) productionManager.syncDeliveryStatus(booking);
        else if (booking.getGoodType() == DeliveryGoodType.MATERIAL) markMaterialReceiptItemsShipped(booking);
        return deliveryBookingConverter.toDto(booking);
    }

    private static final List<DeliveryRequestStatus> SHIPPED_STATUSES =
        List.of(DeliveryRequestStatus.SHIPPED, DeliveryRequestStatus.DELIVERED);

    private void markMaterialReceiptItemsShipped(DeliveryBooking booking) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        var shippedRequestIds = requests.stream()
            .filter(r -> SHIPPED_STATUSES.contains(r.getStatus()))
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();

        var affectedItemIds = shippedRequestIds.isEmpty()
            ? requests.stream()
                .map(DeliveryRequest::getId)
                .filter(Objects::nonNull)
                .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
                .map(s -> s.getReceiptItem() != null ? s.getReceiptItem().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList()
            : shippedRequestIds.stream()
                .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
                .map(s -> s.getReceiptItem() != null ? s.getReceiptItem().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (!affectedItemIds.isEmpty()) {
            var items = materialPurchaseReceiptItemRepository.findAllById(affectedItemIds);
            items.forEach(item -> item.setIsShipped(true));
            materialPurchaseReceiptItemRepository.saveAll(items);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto markDelivered(Long id, DeliveryBookingMarkDeliveredCommand command) {
        var booking = deliveryBookingRepository.require(id);
        LocalDate deliveredAt = command != null ? command.getDeliveredAt() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.SHIPPED, "货运单状态无效，仅已出运可标记已送达");
        booking.setDeliveredAt(deliveredAt != null ? deliveredAt : LocalDate.now());
        booking.setDeliveredRemark(remark);
        booking.setStatus(DeliveryBookingStatus.DELIVERED);
        deliveryBookingRepository.save(booking);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.DELIVERED);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto cancelBooked(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.BOOKED, "仅已订舱可取消订舱");
        booking.setBookedAt(null);
        booking.setBookingNo(null);
        booking.setBookingRemark(null);
        booking.setStatus(DeliveryBookingStatus.EFFECTIVE);
        deliveryBookingRepository.save(booking);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.ONGOING);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto cancelCargoReady(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.CARGO_READY, "仅已齐货可取消齐货");
        booking.setCargoReadyAt(null);
        booking.setCargoReadyRemark(null);
        booking.setShippedAt(null);
        booking.setShippedRemark(null);
        booking.setDeliveredAt(null);
        booking.setDeliveredRemark(null);
        booking.setStatus(DeliveryBookingStatus.BOOKED);
        deliveryBookingRepository.save(booking);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.BOOKED);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto cancelShipped(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.SHIPPED, "仅已出运可取消出运");
        booking.setShippedAt(null);
        booking.setShippedRemark(null);
        booking.setDeliveredAt(null);
        booking.setDeliveredRemark(null);
        booking.setStatus(DeliveryBookingStatus.CARGO_READY);
        deliveryBookingRepository.save(booking);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.CARGO_READY);
        if (booking.getGoodType() == DeliveryGoodType.BULK) productionManager.syncDeliveryStatus(booking);
        else if (booking.getGoodType() == DeliveryGoodType.MATERIAL) markMaterialReceiptItemsShipped(booking);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto cancelDelivered(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DELIVERED, "仅已送达可取消送达");
        booking.setDeliveredAt(null);
        booking.setDeliveredRemark(null);
        booking.setStatus(DeliveryBookingStatus.SHIPPED);
        deliveryBookingRepository.save(booking);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.SHIPPED);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markMaterialShipmentStocked(Long materialPurchaseShipmentId, Boolean isStocked) {
        var shipment = materialPurchaseShipmentRepository.require(materialPurchaseShipmentId);
        shipment.setIsStocked(isStocked);
        materialPurchaseShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateBulkShipmentEmlItemNo(Long bulkShipmentId, Long emlHeadId, Integer emlItemNo, Integer itemNo) {
        var shipment = bulkShipmentRepository.require(bulkShipmentId);
        shipment.setEmlHead(emlHeadId != null ? sasNptsEmlHeadRepository.require(emlHeadId) : null);
        shipment.setEmlItemNo(emlItemNo);
        shipment.setItemNo(itemNo);
        bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMaterialShipmentEmlItemNo(Long materialPurchaseShipmentId, Long emlHeadId, Integer emlItemNo, String splitLabel, Integer itemNo) {
        var shipment = materialPurchaseShipmentRepository.require(materialPurchaseShipmentId);
        shipment.setEmlHead(emlHeadId != null ? sasNptsEmlHeadRepository.require(emlHeadId) : null);
        shipment.setEmlItemNo(emlItemNo);
        shipment.setSplitLabel(splitLabel);
        shipment.setItemNo(itemNo);
        materialPurchaseShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto allocateShippingCost(Long bookingId) {
        var booking = deliveryBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可执行费用分摊");

        feeAllocationRepository.deleteByDeliveryBookingId(bookingId);

        if (booking.getGoodType() == DeliveryGoodType.BULK) {
            allocateForBulkShipments(booking);
        } else if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            allocateForMaterialShipments(booking);
        }

        booking = deliveryBookingRepository.save(booking);
        return deliveryBookingConverter.toDto(booking);
    }

    private void allocateForBulkShipments(DeliveryBooking booking) {
        var shipments = bulkShipmentRepository.findByDeliveryBookingId(booking.getId());
        if (shipments.isEmpty()) return;

        var fees = booking.getFees();

        // 规则：费用预计为空时，清除出运明细的分摊费用字段并重新计算成本单价
        if (fees == null || fees.isEmpty()) {
            for (var shipment : shipments) {
                shipment.setShippingCost(BigDecimal.ZERO);
                shipment.setShippingCostUsd(BigDecimal.ZERO);
                priceCalculator.calculateBulkShipmentPricesWithStoredCostRate(shipment);
            }
            bulkShipmentRepository.saveAll(shipments);
            return;
        }

        var method = booking.getFeeAllocationMethod();
        var weights = shipments.stream()
            .map(s -> getAllocationWeight(s, method))
            .toList();

        BigDecimal totalWeight = weights.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) return;

        // 规则：获取当月汇率用于美元转换
        YearMonth ym = YearMonth.now();
        var usdRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Currency.USD);
        BigDecimal usdRate = usdRateOpt.map(MonthlyExchangeRate::getRate).orElse(null);

        // 规则：费用分摊确认后，按出运明细汇总分摊费用
        // 公式：分摊费用（原币）= Σ(fee.expectedAmount × 权重 / 总权重)，按出运明细汇总
        // 公式：分摊费用（美元）= 分摊费用（原币）÷ 汇率（若原币为美元则直接使用原金额）
        Map<Long, BigDecimal> shipmentCostMap = new HashMap<>();
        Map<Long, BigDecimal> shipmentCostUsdMap = new HashMap<>();

        for (var fee : fees) {
            if (fee.getExpectedAmount() == null || fee.getExpectedAmount().compareTo(BigDecimal.ZERO) == 0) continue;

            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < shipments.size(); i++) {
                var shipment = shipments.get(i);
                var weight = weights.get(i);

                BigDecimal share;
                if (i == shipments.size() - 1) {
                    share = fee.getExpectedAmount().subtract(allocated).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                } else {
                    share = fee.getExpectedAmount().multiply(weight)
                        .divide(totalWeight, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    allocated = allocated.add(share);
                }

                // 创建并保存分摊记录
                var allocation = new DeliveryBookingFeeAllocation();
                allocation.setDeliveryBooking(booking);
                allocation.setDeliveryBookingFee(fee);
                allocation.setBulkShipment(shipment);
                allocation.setCurrency(fee.getCurrency());
                allocation.setAllocatedAmount(share);
                feeAllocationRepository.save(allocation);

                // 汇总原币金额到出运明细
                shipmentCostMap.merge(shipment.getId(), share, BigDecimal::add);

// 转换为美元金额
                BigDecimal shareUsd;
                if (Currency.isUsd(fee.getCurrency())) {
                    shareUsd = share;
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                } else if (usdRate != null && usdRate.compareTo(BigDecimal.ZERO) > 0) {
                    shareUsd = share.divide(usdRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                }
                // 规则：汇率不可用时跳过美元金额汇总，原币金额正常汇总
            }
        }

        // 规则：写入出运明细的分摊费用字段，并使用已存储的成本率计算成本单价
        for (var shipment : shipments) {
            var cost = shipmentCostMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            var costUsd = shipmentCostUsdMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            shipment.setShippingCost(cost);
            shipment.setShippingCostUsd(costUsd);
            priceCalculator.calculateBulkShipmentPricesWithStoredCostRate(shipment);
        }
        bulkShipmentRepository.saveAll(shipments);
    }

    private void allocateForMaterialShipments(DeliveryBooking booking) {
        var requestIds = deliveryRequestRepository.findByDeliveryBookingId(booking.getId())
            .stream().map(DeliveryRequest::getId).filter(Objects::nonNull).toList();
        if (requestIds.isEmpty()) return;

        var shipments = materialPurchaseShipmentRepository.findByDeliveryRequestIdIn(requestIds);
        if (shipments.isEmpty()) return;

        var fees = booking.getFees();

        // 规则：费用预计为空时，清除出运明细的分摊费用字段并重新计算成本单价
        if (fees == null || fees.isEmpty()) {
            for (var shipment : shipments) {
                shipment.setAllocatedShippingCost(null);
                shipment.setAllocatedShippingCostUsd(null);
                priceCalculator.calculateMaterialPurchaseShipmentPricesWithStoredCostRate(shipment);
            }
            materialPurchaseShipmentRepository.saveAll(shipments);
            return;
        }

        var method = booking.getFeeAllocationMethod();
        var weights = shipments.stream()
            .map(s -> getMaterialAllocationWeight(s, method))
            .toList();

        BigDecimal totalWeight = weights.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) return;

        // 规则：获取当月汇率用于美元转换
        YearMonth ym = YearMonth.now();
        var usdRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Currency.USD);
        BigDecimal usdRate = usdRateOpt.map(MonthlyExchangeRate::getRate).orElse(null);

        // 规则：费用分摊确认后，按出运明细汇总分摊费用
        // 公式：分摊费用（原币）= Σ(fee.expectedAmount × 权重 / 总权重)，按出运明细汇总
        // 公式：分摊费用（美元）= 分摊费用（原币）÷ 汇率（若原币为美元则直接使用原金额）
        Map<Long, BigDecimal> shipmentCostMap = new HashMap<>();
        Map<Long, BigDecimal> shipmentCostUsdMap = new HashMap<>();

        for (var fee : fees) {
            if (fee.getExpectedAmount() == null || fee.getExpectedAmount().compareTo(BigDecimal.ZERO) == 0) continue;

            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < shipments.size(); i++) {
                var shipment = shipments.get(i);
                var weight = weights.get(i);

                BigDecimal share;
                if (i == shipments.size() - 1) {
                    share = fee.getExpectedAmount().subtract(allocated).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                } else {
                    share = fee.getExpectedAmount().multiply(weight)
                        .divide(totalWeight, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    allocated = allocated.add(share);
                }

                // 创建并保存分摊记录
                var allocation = new DeliveryBookingFeeAllocation();
                allocation.setDeliveryBooking(booking);
                allocation.setDeliveryBookingFee(fee);
                allocation.setMaterialPurchaseShipment(shipment);
                allocation.setCurrency(fee.getCurrency());
                allocation.setAllocatedAmount(share);
                feeAllocationRepository.save(allocation);

                // 汇总原币金额到出运明细
                shipmentCostMap.merge(shipment.getId(), share, BigDecimal::add);

                // 转换为美元金额
                BigDecimal shareUsd;
                if (Currency.isUsd(fee.getCurrency())) {
                    shareUsd = share;
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                } else if (usdRate != null && usdRate.compareTo(BigDecimal.ZERO) > 0) {
                    shareUsd = share.divide(usdRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                }
                // 规则：汇率不可用时跳过美元金额汇总，原币金额正常汇总
            }
        }

        // 规则：写入出运明细的分摊费用字段，并使用已存储的成本率计算成本单价
        for (var shipment : shipments) {
            var cost = shipmentCostMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            var costUsd = shipmentCostUsdMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            shipment.setAllocatedShippingCost(cost);
            shipment.setAllocatedShippingCostUsd(costUsd);
            priceCalculator.calculateMaterialPurchaseShipmentPricesWithStoredCostRate(shipment);
        }
        materialPurchaseShipmentRepository.saveAll(shipments);
    }

    @Transactional(readOnly = true)
    public List<DeliveryBookingFeeAllocationDto> listFeeAllocations(Long bookingId) {
        return feeAllocationRepository.findByDeliveryBookingId(bookingId)
            .stream()
            .map(feeAllocationConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DeliveryBookingFeeAllocationDto> listShipmentFeeAllocations(Long shipmentId) {
        return feeAllocationRepository.findByBulkShipmentId(shipmentId)
            .stream()
            .map(feeAllocationConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DeliveryBookingFeeAllocationDto> listMaterialShipmentFeeAllocations(Long materialShipmentId) {
        return feeAllocationRepository.findByMaterialPurchaseShipmentId(materialShipmentId)
            .stream()
            .map(feeAllocationConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Map<Long, List<DeliveryBookingFeeAllocationDto>> listShipmentFeeAllocationsByBooking(Long bookingId) {
        var shipments = bulkShipmentRepository.findByDeliveryBookingId(bookingId);
        if (shipments.isEmpty()) return Map.of();

        var shipmentIds = shipments.stream().map(AbstractDomainRoot::getId).toList();
        var allocations = feeAllocationRepository.findByBulkShipmentIdIn(shipmentIds);

        return allocations.stream()
            .map(feeAllocationConverter::toDto)
            .collect(Collectors.groupingBy(DeliveryBookingFeeAllocationDto::getBulkShipmentId));
    }

    @Transactional(readOnly = true)
    public Map<Long, List<DeliveryBookingFeeAllocationDto>> listMaterialShipmentFeeAllocationsByBooking(Long bookingId) {
        var requestIds = deliveryRequestRepository.findByDeliveryBookingId(bookingId)
            .stream().map(DeliveryRequest::getId).filter(Objects::nonNull).toList();
        if (requestIds.isEmpty()) return Map.of();

        var shipments = materialPurchaseShipmentRepository.findByDeliveryRequestIdIn(requestIds);
        if (shipments.isEmpty()) return Map.of();

        var shipmentIds = shipments.stream().map(AbstractDomainRoot::getId).toList();
        var allocations = feeAllocationRepository.findByMaterialPurchaseShipmentIdIn(shipmentIds);

        return allocations.stream()
            .map(feeAllocationConverter::toDto)
            .collect(Collectors.groupingBy(DeliveryBookingFeeAllocationDto::getMaterialPurchaseShipmentId));
    }

    private BigDecimal getAllocationWeight(BulkShipment shipment, FeeAllocationMethod method) {
        return switch (method) {
            case QUANTITY -> shipment.getShipQuantity() != null
                ? BigDecimal.valueOf(shipment.getShipQuantity()) : BigDecimal.ZERO;
            case GROSS_WEIGHT -> shipment.getTotalGrossWeight() != null
                ? shipment.getTotalGrossWeight() : BigDecimal.ZERO;
            case NET_WEIGHT -> shipment.getTotalNetWeight() != null
                ? shipment.getTotalNetWeight() : BigDecimal.ZERO;
            case VOLUME -> shipment.getTotalVolume() != null
                ? shipment.getTotalVolume() : BigDecimal.ZERO;
            case VALUE -> shipment.getTotalAmount() != null
                ? shipment.getTotalAmount() : BigDecimal.ZERO;
            default -> BigDecimal.ZERO;
        };
    }

    private BigDecimal getMaterialAllocationWeight(MaterialPurchaseShipment shipment, FeeAllocationMethod method) {
        return switch (method) {
            case QUANTITY -> shipment.getShipQuantity() != null
                ? shipment.getShipQuantity() : BigDecimal.ZERO;
            case GROSS_WEIGHT -> shipment.getTotalGrossWeight() != null
                ? shipment.getTotalGrossWeight() : BigDecimal.ZERO;
            case NET_WEIGHT -> shipment.getTotalNetWeight() != null
                ? shipment.getTotalNetWeight() : BigDecimal.ZERO;
            case VOLUME -> shipment.getTotalVolume() != null
                ? shipment.getTotalVolume() : BigDecimal.ZERO;
            case VALUE -> shipment.getTotalAmount() != null
                ? shipment.getTotalAmount() : BigDecimal.ZERO;
            default -> BigDecimal.ZERO;
        };
    }

    public void updateDeclarationElement(DeclarationElementUpdateCommand command) {
        var good = cusDeclareGoodRepository.findById(command.getCusDeclareGoodId()).orElse(null);
        if (good == null) return;

        good.setGdsHsCode(command.getHsCode());
        good.setGdsName(command.getDeclarationName());
        good.setDeclarationElement(command.getDeclarationElement());
        good.setStuff(command.getStuff());
        good.setGoodsSpec(command.getGoodsSpec());
        good.setGoodsModel(command.getGoodsModel());
        good.setGoodsBrand(command.getGoodsBrand());
        good.setDeclUnit(command.getUnit());
        good.setDestPlaceCode(command.getDomesticSource());
        cusDeclareGoodRepository.save(good);

        var existingTemplate = declarationElementRepository.findExactMatch(
            command.getType(),
            command.getStyleId(),
            command.getMaterialId(),
            command.getHsCode(),
            command.getDeclarationName(),
            command.getDeclarationElement(),
            command.getUnit(),
            command.getDomesticSource()
        );

        if (existingTemplate.isPresent()) {
            return;
        }

        var template = new DeclarationElement();
        template.setType(command.getType());
        if (command.getType() == DeclarationElementType.BULK && command.getStyleId() != null) {
            template.setStyle(styleRepository.require(command.getStyleId()));
        } else if (command.getType() == DeclarationElementType.MATERIAL && command.getMaterialId() != null) {
            template.setMaterial(materialRepository.require(command.getMaterialId()));
        }
        template.setHsCode(command.getHsCode());
        template.setDeclarationName(command.getDeclarationName());
        template.setDeclarationElement(command.getDeclarationElement());
        template.setUnit(command.getUnit());
        template.setDomesticSource(command.getDomesticSource());
        declarationElementRepository.save(template);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDeclarationElements(List<DeclarationElementUpdateCommand> commands) {
        for (DeclarationElementUpdateCommand command : commands) {
            updateDeclarationElement(command);
        }
    }

    @Transactional(readOnly = true)
    public Optional<DeclarationElementDto> getLatestDeclarationElementTemplate(DeclarationElementType type, Long styleId, Long materialId) {
        if (type == DeclarationElementType.BULK && styleId != null) {
            return declarationElementRepository.findFirstByStyle_IdOrderByCreateAtDesc(styleId)
                .map(declarationElementConverter::toDto);
        } else if (type == DeclarationElementType.MATERIAL && materialId != null) {
            return declarationElementRepository.findFirstByMaterial_IdOrderByCreateAtDesc(materialId)
                .map(declarationElementConverter::toDto);
        }
        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public List<CusDeclareGoodDto> listDeclarationGoods(Long bookingFileId) {
        var file = deliveryBookingFileRepository.findById(bookingFileId).orElse(null);
        if (file == null || file.getCusDeclareHead() == null) {
            return List.of();
        }
        var head = file.getCusDeclareHead();
        var goods = cusDeclareGoodRepository.findByCusDeclareHead(head);
        return goods.stream().map(cusDeclareGoodConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto recalculateCosts(Long bookingId) {
        var booking = deliveryBookingRepository.require(bookingId);
        var customer = booking.getCustomer();

        if (booking.getGoodType() == DeliveryGoodType.BULK) {
            recalculateBulkShipmentCosts(booking, customer);
        } else if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            recalculateMaterialShipmentCosts(booking, customer);
        }

        booking = deliveryBookingRepository.save(booking);
        return deliveryBookingConverter.toDto(booking);
    }

    private void recalculateBulkShipmentCosts(DeliveryBooking booking, Customer customer) {
        var shipments = bulkShipmentRepository.findByDeliveryBookingId(booking.getId());
        if (shipments.isEmpty()) return;

        for (var shipment : shipments) {
            var shipmentCustomer = shipment.getCustomer() != null ? shipment.getCustomer() : customer;
            if (shipmentCustomer == null) continue;

            var businessDate = LocalDate.now();
            var profitRateOpt = profitRateRepository
                .findByCustomerIdAndEffectiveDateAndBizType(shipmentCustomer.getId(), businessDate, ProfitRateBizType.BULK);
            var profitRate = profitRateOpt.orElse(null);

            priceCalculator.calculateBulkShipmentPrices(shipment, profitRate);
        }
        bulkShipmentRepository.saveAll(shipments);
    }

    private void recalculateMaterialShipmentCosts(DeliveryBooking booking, Customer customer) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        if (requests.isEmpty()) return;

        var requestIds = requests.stream().map(DeliveryRequest::getId).filter(Objects::nonNull).toList();
        var shipments = materialPurchaseShipmentRepository.findByDeliveryRequestIdIn(requestIds);
        if (shipments.isEmpty()) return;

        YearMonth ym = YearMonth.now();
        var cnyRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Currency.CNY);
        BigDecimal cnyRate = cnyRateOpt.map(MonthlyExchangeRate::getRate).orElse(null);

        var firstRequest = requests.stream().findFirst().orElse(null);
        var portOfDestination = firstRequest != null ? firstRequest.getPortOfDestination() : null;
        List<TaxRate> taxRates = StringUtils.isNotBlank(portOfDestination)
            ? taxRateProvider.findAll(LocalDate.now(), portOfDestination) : Collections.emptyList();
        var taxRateList = TaxRateList.of(taxRates);

        for (var shipment : shipments) {
            var shipmentCustomer = shipment.getCustomer() != null ? shipment.getCustomer() : customer;
            if (shipmentCustomer == null) continue;

            var businessDate = LocalDate.now();
            var profitRateOpt = profitRateRepository
                .findByCustomerIdAndEffectiveDateAndBizType(shipmentCustomer.getId(), businessDate, ProfitRateBizType.MATERIAL);
            var profitRate = profitRateOpt.orElse(null);

            priceCalculator.calculateMaterialPurchaseShipmentPrices(shipment, profitRate);

            if (cnyRate != null) {
                shipment.setCnyExchangeRate(cnyRate);
            }

            shipment.setCustomsTaxRate(taxRateList.getTotalRate());
            if (shipment.getClearanceUnitPrice() != null && shipment.getShipQuantity() != null) {
                var taxAmount = taxRateList.calculateTaxAmount(shipment.getClearanceUnitPrice(), shipment.getShipQuantity());
                shipment.setCustomsTaxAmount(taxAmount);
            }
        }
        materialPurchaseShipmentRepository.saveAll(shipments);
    }
}
