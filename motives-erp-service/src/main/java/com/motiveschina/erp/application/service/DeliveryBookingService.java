package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.*;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.LedgerManager;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.model.command.DeclarationElementUpdateCommand;
import com.motiveschina.erp.application.model.command.DeliveryBookingCreateCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.DeliveryBookingQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.customs.*;
import com.motiveschina.erp.domain.delivery.booking.*;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.profit.ProfitRate;
import com.motiveschina.erp.domain.sys.profit.ProfitRateBizType;
import com.motiveschina.erp.domain.sys.profit.ProfitRateRepository;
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
    private final MaterialShipmentRepository materialShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final DeliveryBookingFileRepository deliveryBookingFileRepository;
    private final LedgerManager ledgerManager;
    private final ProductionManager productionManager;
    private final DeliveryBookingConverter deliveryBookingConverter;
    private final DeliveryBookingFileConverter deliveryBookingFileConverter;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ForwarderRepository forwarderRepository;
    private final MaterialShipmentConverter materialShipmentConverter;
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
    private final DeliveryBookingExportAggregator deliveryBookingExportAggregator;
    private final DeliveryBookingFeeAllocator deliveryBookingFeeAllocator;
    private final DeliveryBookingExcelFiller deliveryBookingExcelFiller;
    private final DeliveryBookingDocumentBuilder deliveryBookingDocumentBuilder;


    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto create(DeliveryBookingCreateCommand command) {
        var booking = new DeliveryBooking();
        booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_BOOKING));
        booking.setCustomer(customerRepository.require(command.getCustomerId()));
        booking.setGoodType(command.getGoodType() != null ? command.getGoodType() : DeliveryGoodType.BULK);
        booking.setTradeMode(command.getTradeMode() != null ? command.getTradeMode() : DeliveryTradeMode.EXPORT);

        // 规则：物料出口场景买卖方必填
        if (booking.getGoodType() == DeliveryGoodType.MATERIAL
            && (booking.getTradeMode() == DeliveryTradeMode.EXPORT || booking.getTradeMode() == null)) {
            AssertionUtils.must(command.getBuyerId() != null, "物料出口场景请选择买方");
            AssertionUtils.must(command.getSellerId() != null, "物料出口场景请选择卖方");
        }

        booking.setBuyer(command.getBuyerId() != null ? companyRepository.require(command.getBuyerId()) : null);
        booking.setSellers(command.getSellerId() != null ? companyRepository.require(command.getSellerId()) : null);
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

    /**
     * 订舱单据列表：返回该订舱下所有类型单据（发票/箱单/合同/报关单）
     */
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
                AssertionUtils.must(!allocations.isEmpty(), "请先执行运输成本分摊后再提交");
            }
        }

        if (booking.getGoodType() == DeliveryGoodType.MATERIAL && booking.getTradeMode() == DeliveryTradeMode.EXPORT) {
            // 规则：物料出运订舱必须设置买卖方
            AssertionUtils.must(booking.getSellers() != null, "物料出运订舱必须设置卖方");
            AssertionUtils.must(booking.getBuyer() != null, "物料出运订舱必须设置买方");

            // 规则：校验所有关联委托的买卖方与订舱一致
            var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
            for (var request : requests) {
                AssertionUtils.must(request.getSeller() != null && Objects.equals(request.getSeller().getId(), booking.getSellers().getId()),
                    "委托卖方与订舱卖方不一致");
                AssertionUtils.must(request.getBuyer() != null && Objects.equals(request.getBuyer().getId(), booking.getBuyer().getId()),
                    "委托买方与订舱买方不一致");
            }

            validateMarkupCoefficientForOverseasBuyer(booking);
            refreshAllMaterialShipmentAdjustedAmount(booking);
        }

        // 规则：成衣类型出运订舱提交时，计算所有 BulkShipment 的单价
        if (booking.getGoodType() == DeliveryGoodType.BULK) {
            refreshAllBulkShipmentPrices(booking);
        }

        booking.setStatus(DeliveryBookingStatus.EFFECTIVE);
        deliveryBookingRepository.save(booking);

        // 规则：订舱提交后，关联的出运委托状态变为已完成
        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        for (var request : requests) {
            request.setStatus(DeliveryRequestStatus.COMPLETED);
        }
        deliveryRequestRepository.saveAll(requests);

        // 规则：订舱提交后，标记出货单已走货
        var shipments = bulkShipmentRepository.findByDeliveryBookingId(booking.getId());
        for (var shipment : shipments) {
            shipment.markShipped();
        }
        bulkShipmentRepository.saveAll(shipments);

        if (booking.getGoodType() == DeliveryGoodType.BULK) {
            productionManager.syncDeliveryStatus(booking);
        } else if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            markMaterialBatchesShipped(booking);
            if (booking.getTradeMode() == DeliveryTradeMode.EXPORT) {
                ledgerManager.createIntercompanyLedgerForBooking(booking);
            }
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

        if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            ledgerManager.deleteIntercompanyLedgerForBooking(booking);
        }

        // 规则：订舱撤销后，关联的出运委托恢复为受理中状态（允许重新编辑/移除）
        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        for (var request : requests) {
            request.setStatus(DeliveryRequestStatus.ONGOING);
        }
        deliveryRequestRepository.saveAll(requests);

        // 规则：订舱撤销后，撤销出货单走货状态
        var shipments = bulkShipmentRepository.findByDeliveryBookingId(booking.getId());
        for (var shipment : shipments) {
            shipment.revokeShipment();
        }
        bulkShipmentRepository.saveAll(shipments);

        booking.setStatus(DeliveryBookingStatus.DRAFT);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态的订舱可以删除");
        onBookingDetached(id);
        feeAllocationRepository.deleteByDeliveryBookingId(id);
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

        // 规则：物料出运场景 buyer 必须一致
        if (booking.getGoodType() == DeliveryGoodType.MATERIAL && booking.getTradeMode() == DeliveryTradeMode.EXPORT) {
            var distinctBuyerIds = candidateRequests.stream()
                .map(DeliveryRequest::getBuyer)
                .filter(Objects::nonNull)
                .map(AbstractDomainRoot::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

            AssertionUtils.must(!distinctBuyerIds.isEmpty(), "物料出运委托必须设置买方");
            if (distinctBuyerIds.size() > 1) {
                AssertionUtils.must(false, "本次选择的出运委托涉及多个买方公司（不一致），请先拆分选择：" + companyNames(distinctBuyerIds));
            }
            if (booking.getBuyer() != null && !distinctBuyerIds.isEmpty()
                && !Objects.equals(booking.getBuyer().getId(), distinctBuyerIds.get(0))) {
                AssertionUtils.must(false,
                    "委托买方与订舱买方不一致。当前订舱买方为「" + booking.getBuyer().getName()
                    + "」，本次选择买方为「" + companyName(distinctBuyerIds.get(0)) + "」");
            }
            if (booking.getBuyer() == null && distinctBuyerIds.size() == 1) {
                booking.setBuyer(companyRepository.require(distinctBuyerIds.get(0)));
            }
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

            List<BulkShipment> bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(requestId);
            for (var ship : bulkShipments) {
                ship.setDeliveryBookingId(bookingId);
            }
            bulkShipmentRepository.saveAll(bulkShipments);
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
        var shipments = materialShipmentRepository.findByDeliveryRequestId(requestId);
        List<MaterialShipment> updateList = new ArrayList<>();
        for (var shipment : shipments) {
            if (shipment.getTotalAmount() != null && profitRate.getCostRate() != null) {
                var adjustedAmount = shipment.getTotalAmount()
                    .divide(profitRate.getCostRate(), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                shipment.setAdjustedAmount(adjustedAmount);
                shipment.setProfitRateId(profitRate.getId());
                updateList.add(shipment);
            }
        }
        materialShipmentRepository.saveAll(updateList);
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
            ym.getYear(), ym.getMonthValue(), Money.CNY);
        BigDecimal currentCnyRate = cnyRateOpt.map(MonthlyExchangeRate::getRate).orElse(null);

        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        var shipments = materialShipmentRepository.findByDeliveryRequestIdIn(requests.stream().map(DeliveryRequest::getId).toList());

        // 规则：获取税率配置
        var firstRequest = requests.stream().findFirst().orElse(null);
        var shipDate = firstRequest != null ? firstRequest.getShipDate() : null;
        var country = firstRequest != null ? firstRequest.getPortOfDestination() : null;
        List<TaxRate> taxRates = (shipDate != null && StringUtils.isNotBlank(country))
            ? taxRateProvider.findAll(shipDate, country) : Collections.emptyList();
        var taxRateList = TaxRateList.of(taxRates);
        var totalRate = taxRateList.getTotalRate();

        List<MaterialShipment> updateList = new ArrayList<>();
        for (var shipment : shipments) {
            // 规则：计算成本单价、报关单价、清关单价
            priceCalculator.calculateMaterialShipmentPrices(shipment, profitRate);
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
                if (!updateList.contains(shipment)) {
                    updateList.add(shipment);
                }
            }
        }
        materialShipmentRepository.saveAll(updateList);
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
        }
        bulkShipmentRepository.saveAll(bulkShipments);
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

    /**
     * 添加委托用：严格解析卖方 companyId。多卖方时直接抛出提示，阻止添加。
     */
    private Long resolveSellerCompanyIdFromRequestStrict(DeliveryRequest request) {
        if (request == null || request.getId() == null) return null;
        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            var companyIds = resolveSellerCompanyIdsFromRequest(request);
            if (companyIds.isEmpty()) return null;
            AssertionUtils.must(companyIds.size() == 1, "该出运委托涉及多个采购单公司抬头（卖方不一致），请先拆分委托/订舱");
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
            List<BulkShipment> bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(requestId);
            for (var ship : bulkShipments) {
                ship.setDeliveryBookingId(null);
            }
            bulkShipmentRepository.saveAll(bulkShipments);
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
            var bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(reqId);
            for (var ship : bulkShipments) {
                ship.setDeliveryBookingId(null);
            }
            bulkShipmentRepository.saveAll(bulkShipments);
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
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可维护运输成本预计");

        // 规则：删除运输成本分摊记录（运输成本预计变更后需要重新分摊）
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

    /**
     * 列表展示用：解析委托涉及的卖方 companyId 列表（允许多值）。
     */
    private List<Long> resolveSellerCompanyIdsFromRequest(DeliveryRequest request) {
        if (request == null || request.getId() == null) return List.of();
        Long requestId = request.getId();
        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            return materialShipmentRepository.findByDeliveryRequestId(requestId).stream()
                .map(MaterialShipment::getPurchaseOrder)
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
    public List<MaterialShipmentDto> listMaterialShipments(Long bookingId) {
        var requestIds = deliveryRequestRepository.findByDeliveryBookingId(bookingId).stream()
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();
        if (requestIds.isEmpty()) return List.of();
        return materialShipmentRepository.findByDeliveryRequestIdIn(requestIds).stream()
            .map(materialShipmentConverter::toDto)
            .toList();
    }

    /**
     * 订舱单据生成：根据出运明细重新生成订舱发票（订舱单据）记录 ，并同步写入 CusDeclareHead/CusDeclareGood 表结构
     */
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
            var materialGroups = deliveryBookingDocumentBuilder.buildMaterialGroups(bookingId);
            for (var entry : materialGroups.entrySet()) {
                var group = entry.getValue();
                var dto = deliveryBookingDocumentBuilder.buildFileDtoFromMaterialGroup(group);
                if (dto == null) continue;
                var head = deliveryBookingDocumentBuilder.buildCusDeclareHeadFromMaterialGroup(booking, group, requests);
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
            var bulkGroups = deliveryBookingDocumentBuilder.buildBulkGroups(bookingId);
            for (var entry : bulkGroups.entrySet()) {
                var group = entry.getValue();
                var dto = deliveryBookingDocumentBuilder.buildFileDtoFromBulkGroup(group);
                if (dto == null) continue;
                var head = deliveryBookingDocumentBuilder.buildCusDeclareHeadFromBulkGroup(booking, group, requests);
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

    @Transactional(readOnly = true)
    public List<DeliveryBookingFileDto> getBookingFiles(Long bookingId) {
        var materialGroups = deliveryBookingDocumentBuilder.buildMaterialGroups(bookingId);
        var bulkGroups = deliveryBookingDocumentBuilder.buildBulkGroups(bookingId);
        List<DeliveryBookingFileDto> baseList = new ArrayList<>();
        materialGroups.forEach((k, v) -> {
            var dto = deliveryBookingDocumentBuilder.buildFileDtoFromMaterialGroup(v);
            if (dto != null) {
                baseList.add(dto);
            }
        });
        bulkGroups.forEach((k, v) -> {
            var dto = deliveryBookingDocumentBuilder.buildFileDtoFromBulkGroup(v);
            if (dto != null) {
                baseList.add(dto);
            }
        });

        var docs = deliveryBookingFileRepository.findByDeliveryBookingId(bookingId);
        Map<String, DeliveryBookingFile> docMap = deliveryBookingDocumentBuilder.buildFileDocMap(docs);

        for (var dto : baseList) {
            String key = deliveryBookingDocumentBuilder.docKey(dto.getGoodType() != null ? dto.getGoodType().name() : null, dto.getGroupInvoiceNo(), dto.getGroupSplitLabel(), dto.getGroupEmlHeadId());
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


    /**
     * 按订舱发票分组获取导出用表头与表体行数据。
     */
    @Transactional(readOnly = true)
    public DeliveryBookingExportContext getInvoiceExportContext(Long invoiceId) {
        DeliveryBookingFileDto dto = getInvoiceForExport(invoiceId);
        var file = deliveryBookingFileRepository.require(invoiceId);
        var booking = Objects.requireNonNull(file.getDeliveryBooking());
        Long bookingId = booking.getId();

        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);
        var requestAgg = deliveryBookingExportAggregator.aggregateRequestHeader(requests);

        var materialGroups = deliveryBookingDocumentBuilder.buildMaterialGroups(bookingId);
        var bulkGroups = deliveryBookingDocumentBuilder.buildBulkGroups(bookingId);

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


    private GroupBuildResult buildFromMaterialGroup(Long bookingId, DeliveryBookingFile file, Map<String, List<MaterialShipment>> materialGroups) {
        // MATERIAL 分组 key：与 buildMaterialGroupKey 一致 = bookingId + ":MATERIAL:" + invoiceNo + ":" + splitLabel
        String key = bookingId + ":MATERIAL:"
                     + Optional.ofNullable(file.getGroupInvoiceNo()).orElse("")
                     + ":"
                     + Optional.ofNullable(file.getGroupSplitLabel()).orElse("");
        var group = materialGroups.get(key);
        if (group == null || group.isEmpty()) {
            return new GroupBuildResult(null, null, null, null, null, new ArrayList<>(), new ArrayList<>(), "", "", "", "");
        }

        List<MaterialExportAgg> aggs = deliveryBookingExportAggregator.buildMaterialExportAggs(group);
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
            var item = s.getMaterialBatch();
            String itemNoStr = Objects.nonNull(s.getItemNo()) ? String.valueOf(s.getItemNo()) : String.valueOf(i + 1);
            String desc = mat != null ? (StringUtils.isNotBlank(mat.getInvoiceName()) ? mat.getInvoiceName() : mat.getCode()) : "";
            String spec = mat != null ? mat.getSpecification() : null;
            String comp = mat != null ? mat.getComposition() : null;
            String hs = s.getHsCode();
            String country = supplier != null ? supplier.getCountry() : null;
            String qty = a.shipQty().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.shipQty(), 2) : null;
            String unitCode = mat != null ? mat.getBaseUnit() : null;
            String unit = deliveryBookingExcelFiller.getUnitLabel(unitCode);
            String unitPrice = null;
            if (a.shipQty().compareTo(BigDecimal.ZERO) > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = a.totalAmount().divide(a.shipQty(), 2, RoundingMode.HALF_UP).toPlainString();
            } else if (item != null && item.getContractUnitPrice() != null) {
                unitPrice = deliveryBookingExcelFiller.formatDecimal(item.getContractUnitPrice(), 2);
            }
            String total = a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.totalAmount(), 2) : null;
            String customsName = mat != null ? mat.getInvoiceName() : null;
            String domesticSource = supplier != null ? supplier.getAddress() : null;
            lineRows.add(new String[]{
                itemNoStr, desc, spec, comp, hs, country, qty, unit, unitPrice, total, customsName, unit, domesticSource
            });

            // 箱单表体：货物名称/幅宽/成分/出口数量/计量单位/净重/毛重/体积/箱数
            String width = spec;
            String netW = a.totalNet().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.totalNet(), 2) : null;
            String grossW = a.totalGross().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.totalGross(), 2) : null;
            String vol = a.totalVol().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.totalVol(), 3) : null;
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
            deliveryBookingExcelFiller.formatDecimal(packingNetTotal, 2),
            deliveryBookingExcelFiller.formatDecimal(packingGrossTotal, 2),
            deliveryBookingExcelFiller.formatDecimal(packingVolumeTotal, 3),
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

        List<BulkExportAgg> bulkAggs = deliveryBookingExportAggregator.buildBulkExportAggs(group);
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
            String unit = deliveryBookingExcelFiller.getUnitLabel(unitCode);
            String qty = a.shipQty() > 0 ? String.valueOf(a.shipQty()) : null;
            String unitPrice = null;
            if (a.shipQty() > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = a.totalAmount().divide(BigDecimal.valueOf(a.shipQty()), 2, RoundingMode.HALF_UP).toPlainString();
            } else if (order != null && order.getUnitPrice() != null) {
                unitPrice = deliveryBookingExcelFiller.formatDecimal(order.getUnitPrice(), 2);
            }
            String total = a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.totalAmount(), 2) : null;
            lineRows.add(new String[]{
                itemNoStr, desc, "", "", "", factory != null ? factory.getCountry() : null, qty, unit, unitPrice, total, desc, unit, factory != null ? factory.getAddress() : null
            });

            // 箱单表体：货物名称/幅宽/成分/出口数量/计量单位/净重/毛重/体积/箱数
            String netW = a.totalNet().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.totalNet(), 2) : null;
            String grossW = a.totalGross().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.totalGross(), 2) : null;
            String vol = a.totalVol().compareTo(BigDecimal.ZERO) > 0 ? deliveryBookingExcelFiller.formatDecimal(a.totalVol(), 3) : null;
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
            deliveryBookingExcelFiller.formatDecimal(packingNetTotal, 2),
            deliveryBookingExcelFiller.formatDecimal(packingGrossTotal, 2),
            deliveryBookingExcelFiller.formatDecimal(packingVolumeTotal, 3),
            deliveryBookingExcelFiller.formatDecimal(packingCartonTotal, 0)
        );
    }

    /**
     * 校验并在内存中生成发票 Excel，返回字节数组。根据报关模式和业务类型选择模板。
     */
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
                    deliveryBookingExcelFiller.fillImportInvoiceSheet(ctx, workbook.getSheet("发票"));
                    deliveryBookingExcelFiller.fillImportPackingSheet(ctx, workbook.getSheet("箱单"));
                    deliveryBookingExcelFiller.fillImportContractSheet(ctx, workbook.getSheet("合同"));
                } else if (ctx.goodType() == DeliveryGoodType.BULK) {
                    deliveryBookingExcelFiller.fillBulkInvoiceSheet(ctx, workbook.getSheet("发票"));
                    deliveryBookingExcelFiller.fillBulkPackingSheet(ctx, workbook.getSheet("箱单"));
                    deliveryBookingExcelFiller.fillBulkContractSheet(ctx, workbook.getSheet("合同"));
                } else {
                    deliveryBookingExcelFiller.fillInvoiceSheet(ctx, workbook.getSheet("发票"));
                    deliveryBookingExcelFiller.fillPackingSheet(ctx, workbook.getSheet("箱单"));
                    deliveryBookingExcelFiller.fillContractSheet(ctx, workbook.getSheet("合同"));
                }
                deliveryBookingExcelFiller.fillDeclareSheet(ctx, workbook.getSheet("报关单"));
                deliveryBookingExcelFiller.fillDeclarationElementSheet(ctx, workbook.getSheet("申报要素"), tradeMode, ctx.goodType());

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

    /**
     * 校验并获取导出发票数据（供其他处复用）
     */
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

    /**
     * 订舱单据导出：根据报关模式选择模板，文件名「出运订舱_走货发票号.xlsx」
     */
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

    private void markMaterialBatchesShipped(DeliveryBooking booking) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        var requestIds = requests.stream()
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();
        if (requestIds.isEmpty()) return;

        var affectedItemIds = materialShipmentRepository.findByDeliveryRequestIdIn(requestIds).stream()
            .map(s -> s.getMaterialBatch() != null ? s.getMaterialBatch().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (!affectedItemIds.isEmpty()) {
            var items = materialBatchRepository.findAllById(affectedItemIds);
            items.forEach(item -> item.setIsShipped(true));
            materialBatchRepository.saveAll(items);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void markMaterialShipmentStocked(Long materialShipmentId, Boolean isStocked) {
        var shipment = materialShipmentRepository.require(materialShipmentId);
        shipment.setIsStocked(isStocked);
        materialShipmentRepository.save(shipment);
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
    public void updateMaterialShipmentEmlItemNo(Long materialShipmentId, Long emlHeadId, Integer emlItemNo, String splitLabel, Integer itemNo) {
        var shipment = materialShipmentRepository.require(materialShipmentId);
        shipment.setEmlHead(emlHeadId != null ? sasNptsEmlHeadRepository.require(emlHeadId) : null);
        shipment.setEmlItemNo(emlItemNo);
        shipment.setSplitLabel(splitLabel);
        shipment.setItemNo(itemNo);
        materialShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto allocateShippingCost(Long bookingId) {
        var booking = deliveryBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可执行运输成本分摊");

        feeAllocationRepository.deleteByDeliveryBookingId(bookingId);

        if (booking.getGoodType() == DeliveryGoodType.BULK) {
            deliveryBookingFeeAllocator.allocateForBulkShipments(booking);
        } else if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            deliveryBookingFeeAllocator.allocateForMaterialShipments(booking);
        }

        booking = deliveryBookingRepository.save(booking);
        return deliveryBookingConverter.toDto(booking);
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
        return feeAllocationRepository.findByMaterialShipmentId(materialShipmentId)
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

        var shipments = materialShipmentRepository.findByDeliveryRequestIdIn(requestIds);
        if (shipments.isEmpty()) return Map.of();

        var shipmentIds = shipments.stream().map(AbstractDomainRoot::getId).toList();
        var allocations = feeAllocationRepository.findByMaterialShipmentIdIn(shipmentIds);

        return allocations.stream()
            .map(feeAllocationConverter::toDto)
            .collect(Collectors.groupingBy(DeliveryBookingFeeAllocationDto::getMaterialShipmentId));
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
        var shipments = materialShipmentRepository.findByDeliveryRequestIdIn(requestIds);
        if (shipments.isEmpty()) return;

        YearMonth ym = YearMonth.now();
        var cnyRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Money.CNY);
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

            priceCalculator.calculateMaterialShipmentPrices(shipment, profitRate);

            if (cnyRate != null) {
                shipment.setCnyExchangeRate(cnyRate);
            }

            shipment.setCustomsTaxRate(taxRateList.getTotalRate());
            if (shipment.getClearanceUnitPrice() != null && shipment.getShipQuantity() != null) {
                var taxAmount = taxRateList.calculateTaxAmount(shipment.getClearanceUnitPrice(), shipment.getShipQuantity());
                shipment.setCustomsTaxAmount(taxAmount);
            }
        }
        materialShipmentRepository.saveAll(shipments);
    }
}
