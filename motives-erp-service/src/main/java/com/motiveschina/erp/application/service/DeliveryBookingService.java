package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.*;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.LedgerManager;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.model.command.DeliveryBookingCreateCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.DeliveryBookingQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.delivery.booking.*;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.profit.ProfitRate;
import com.motiveschina.erp.domain.sys.profit.ProfitRateBizType;
import com.motiveschina.erp.domain.sys.profit.ProfitRateRepository;
import com.motiveschina.erp.domain.sys.tax.TaxRate;
import com.motiveschina.erp.domain.sys.tax.TaxRateList;
import com.motiveschina.erp.domain.sys.tax.TaxRateProvider;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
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
    private final MaterialReceiptRepository materialReceiptRepository;
    private final LedgerManager ledgerManager;
    private final ProductionManager productionManager;
    private final DeliveryBookingConverter deliveryBookingConverter;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ForwarderRepository forwarderRepository;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final CompanyConverter companyConverter;
    private final DeliveryBookingFeeAllocationRepository feeAllocationRepository;
    private final DeliveryBookingFeeAllocationConverter feeAllocationConverter;
    private final ProfitRateRepository profitRateRepository;
    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;
    private final PriceCalculator priceCalculator;
    private final TaxRateProvider taxRateProvider;
    private final DeliveryBookingFeeAllocator deliveryBookingFeeAllocator;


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

        // 规则：订舱提交后，关联的出运委托 deliveryStatus 推进到 COMPLETED
        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        for (var request : requests) {
            request.completeDelivery();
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
            if (booking.getTradeMode() == DeliveryTradeMode.EXPORT) {
                ledgerManager.createIntercompanyLedgerForBooking(booking);
            }
            var materialShipments = materialShipmentRepository.findByDeliveryRequestIdIn(requests.stream().map(DeliveryRequest::getId).toList());
            var materialBatches = materialShipments.stream()
                .map(MaterialShipment::getMaterialBatch)
                .filter(Objects::nonNull)
                .toList();
            for (var batch : materialBatches) {
                batch.setShipmentStatus(CompleteStatus.COMPLETED);
            }
            materialBatchRepository.saveAll(materialBatches);
            // 更新收料单的出运状态
            var receiptIds = materialBatches.stream()
                .map(batch -> batch.getMaterialReceipt() != null ? batch.getMaterialReceipt().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
            for (var receiptId : receiptIds) {
                var receipt = materialReceiptRepository.findById(receiptId).orElse(null);
                if (receipt != null) {
                    receipt.calculateShipmentStatus();
                    materialReceiptRepository.save(receipt);
                }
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

        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());

        if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            ledgerManager.deleteIntercompanyLedgerForBooking(booking);
            var materialShipments = materialShipmentRepository.findByDeliveryRequestIdIn(requests.stream().map(DeliveryRequest::getId).toList());
            var materialBatches = materialShipments.stream()
                .map(MaterialShipment::getMaterialBatch)
                .filter(Objects::nonNull)
                .toList();
            for (var batch : materialBatches) {
                batch.setShipmentStatus(CompleteStatus.ONGOING);
            }
            materialBatchRepository.saveAll(materialBatches);
            // 更新收料单的出运状态
            var receiptIds = materialBatches.stream()
                .map(batch -> batch.getMaterialReceipt() != null ? batch.getMaterialReceipt().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
            for (var receiptId : receiptIds) {
                var receipt = materialReceiptRepository.findById(receiptId).orElse(null);
                if (receipt != null) {
                    receipt.calculateShipmentStatus();
                    materialReceiptRepository.save(receipt);
                }
            }
        }

        // 规则：订舱撤销后，关联的出运委托 deliveryStatus 回退到 PENDING
        for (var request : requests) {
            request.unassignDelivery();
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
            .filter(r -> r.getStatus() == DeliveryRequestStatus.EFFECTIVE)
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
            if (request == null || request.getStatus() != DeliveryRequestStatus.EFFECTIVE) continue;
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
            if (profitRate.getCostRate() != null) {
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
            // 规则：设置税率，税金由 tidy() 自动计算
            shipment.setTariffRate(totalRate);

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
            shipment.setTariffRate(totalRate);
            if (shipment.getClearanceUnitPrice() != null && shipment.getShipQuantity() != null && shipment.getShipQuantity() > 0) {
                var taxAmount = taxRateList.calculateTaxAmount(
                    shipment.getClearanceUnitPrice(),
                    BigDecimal.valueOf(shipment.getShipQuantity())
                );
                shipment.setTariffAmount(taxAmount);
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
            request.unassignDelivery();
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
            req.unassignDelivery();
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
        var requests = deliveryRequestRepository.findAvailableRequestsForBooking(booking.getCustomer().getId(), List.of(DeliveryRequestStatus.EFFECTIVE), goodType, tradeMode);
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

    @Transactional(rollbackFor = Exception.class)
    public void markMaterialShipmentStocked(Long materialShipmentId, Boolean isStocked) {
        var shipment = materialShipmentRepository.require(materialShipmentId);
        shipment.setIsStocked(isStocked);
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



            shipment.setTariffRate(taxRateList.getTotalRate());
        }
        materialShipmentRepository.saveAll(shipments);
    }
}
