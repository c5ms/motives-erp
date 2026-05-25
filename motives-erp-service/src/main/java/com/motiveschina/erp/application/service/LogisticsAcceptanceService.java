package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.*;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.model.command.LogisticsAcceptanceCreateCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.LogisticsAcceptanceQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import com.motiveschina.erp.domain.shipment.logistics.*;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderStatus;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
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
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class LogisticsAcceptanceService {

    private final LogisticsAcceptanceRepository logisticsAcceptanceRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final ProductionManager productionManager;
    private final LogisticsAcceptanceConverter logisticsAcceptanceConverter;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ForwarderRepository forwarderRepository;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final LogisticsFeeAllocationRepository feeAllocationRepository;
    private final LogisticsFeeAllocationConverter feeAllocationConverter;
    private final LogisticsFeeAllocator logisticsFeeAllocator;


    @Transactional(rollbackFor = Exception.class)
    public LogisticsAcceptanceDto create(LogisticsAcceptanceCreateCommand command) {
        var booking = new LogisticsAcceptance();
        booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_LOGISTICS_ACCEPTANCE));
        booking.setCustomer(customerRepository.require(command.getCustomerId()));
        booking.setGoodType(command.getGoodType() != null ? command.getGoodType() : GoodType.BULK);
        booking.setCustomsType(command.getCustomsType() != null ? command.getCustomsType() : CustomsType.EXPORT);

        // 规则：物料出口场景买卖方必填
        if (booking.getGoodType() == GoodType.MATERIAL
            && (booking.getCustomsType() == CustomsType.EXPORT || booking.getCustomsType() == null)) {
            AssertionUtils.must(command.getBuyerId() != null, "物料出口场景请选择买方");
            AssertionUtils.must(command.getSellerId() != null, "物料出口场景请选择卖方");
        }

        booking.setBuyer(command.getBuyerId() != null ? companyRepository.require(command.getBuyerId()) : null);
        booking.setSellers(command.getSellerId() != null ? companyRepository.require(command.getSellerId()) : null);
        booking.setRemark(null);
        return logisticsAcceptanceConverter.toDto(logisticsAcceptanceRepository.save(booking));
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsAcceptanceDto save(LogisticsAcceptanceDto dto) {
        var booking = Optional.ofNullable(dto.getId()).map(logisticsAcceptanceRepository::require).orElseGet(LogisticsAcceptance::new);
        if (booking.isNew()) {
            booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_LOGISTICS_ACCEPTANCE));
        } else {
            AssertionUtils.must(booking.getStatus() == LogisticsAcceptanceStatus.DRAFT, "已生效的物流受理单不允许修改");
        }
        booking.setCustomer(customerRepository.require(dto.getCustomerId()));
        booking.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        booking.setSellers(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        booking.setGoodType(dto.getGoodType());
        booking.setCustomsType(dto.getCustomsType());
        booking.setFeeAllocationMethod(dto.getFeeAllocationMethod());
        booking.setRemark(dto.getRemark());
        return logisticsAcceptanceConverter.toDto(logisticsAcceptanceRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public Page<LogisticsAcceptanceDto> query(LogisticsAcceptanceQuery query, Pageable pageable) {
        var spec = Specifications.query(LogisticsAcceptance.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo().trim() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get("goodType"), query.getGoodType()))
            .and(Objects.nonNull(query.getCustomsType()), (root, q, b) -> b.equal(root.get("customsType"), query.getCustomsType()))
            .and(Objects.nonNull(query.getCreateAtStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(Objects.nonNull(query.getCreateAtEnd()), (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> {
                var sub = Objects.requireNonNull(q).subquery(Long.class);
                var subRoot = sub.from(ShipmentOrder.class);
                sub.select(subRoot.get("id"));
                sub.where(b.equal(subRoot.get("logisticsAcceptanceId"), root.get("id")),
                    b.like(subRoot.get("invoiceNo"), "%" + query.getInvoiceNo().trim() + "%"));
                return b.exists(sub);
            })
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var subBulk = Objects.requireNonNull(q).subquery(Long.class);
                var rootBulk = subBulk.from(BulkShipment.class);
                subBulk.select(rootBulk.get("id"));
                subBulk.where(b.equal(rootBulk.get("logisticsAcceptanceId"), root.get("id")),
                    b.like(rootBulk.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                return b.exists(subBulk);
            })
            .getSpec();
        var page = logisticsAcceptanceRepository.findAll(spec, pageable);
        return page.map(logisticsAcceptanceConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsAcceptanceDto submit(Long id) {
        var booking = logisticsAcceptanceRepository.require(id);
        AssertionUtils.must(booking.getStatus() == LogisticsAcceptanceStatus.DRAFT, "货运单状态无效");

        // 规则：物流受理单提交前必须关联至少一个出运委托单
        var requests = shipmentOrderRepository.findByLogisticsAcceptanceId(booking.getId());
        AssertionUtils.must(!requests.isEmpty(), "物流受理单必须关联至少一个出运委托单才能提交");

        var fees = booking.getFees();
        if (fees != null && !fees.isEmpty()) {
            boolean hasFeeWithAmount = fees.stream()
                .anyMatch(f -> f.getExpectedAmount() != null && f.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0);
            if (hasFeeWithAmount) {
                var allocations = feeAllocationRepository.findByLogisticsAcceptanceId(id);
                AssertionUtils.must(!allocations.isEmpty(), "请先执行运输成本分摊后再提交");
            }
        }

        if (booking.getGoodType() == GoodType.MATERIAL && booking.getCustomsType() == CustomsType.EXPORT) {
            // 规则：物料出运物流受理单必须设置买卖方
            AssertionUtils.must(booking.getSellers() != null, "物料出运物流受理单必须设置卖方");
            AssertionUtils.must(booking.getBuyer() != null, "物料出运物流受理单必须设置买方");
        }

        booking.setStatus(LogisticsAcceptanceStatus.EFFECTIVE);
        logisticsAcceptanceRepository.save(booking);

        // 规则：物流受理单提交后，关联的出运委托 deliveryStatus 推进到 COMPLETED
        for (var request : requests) {
            request.completeDelivery();
        }
        shipmentOrderRepository.saveAll(requests);

        // 规则：物流受理单提交后，标记出货单已走货
        var shipments = bulkShipmentRepository.findByLogisticsAcceptanceId(booking.getId());
        for (var shipment : shipments) {
            shipment.markShipped();
        }
        bulkShipmentRepository.saveAll(shipments);

        if (booking.getGoodType() == GoodType.BULK) {
            productionManager.syncLogisticsStatus(booking);
        } else if (booking.getGoodType() == GoodType.MATERIAL) {
            var materialShipments = materialShipmentRepository.findByShipmentOrderIdIn(requests.stream().map(ShipmentOrder::getId).toList());
            var materialBatches = materialShipments.stream()
                .map(MaterialShipment::getMaterialBatch)
                .filter(Objects::nonNull)
                .toList();
            for (var batch : materialBatches) {
                batch.setShipmentProgress(ShipmentProgress.COMPLETED);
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
                    materialReceiptRepository.save(receipt);
                }
            }
        }

        return logisticsAcceptanceConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsAcceptanceDto revoke(Long id) {
        var booking = logisticsAcceptanceRepository.require(id);
        AssertionUtils.must(booking.getStatus() == LogisticsAcceptanceStatus.EFFECTIVE, "货运单状态无效");

        var requests = shipmentOrderRepository.findByLogisticsAcceptanceId(booking.getId());

        if (booking.getGoodType() == GoodType.MATERIAL) {
            var materialShipments = materialShipmentRepository.findByShipmentOrderIdIn(requests.stream().map(ShipmentOrder::getId).toList());
            var materialBatches = materialShipments.stream()
                .map(MaterialShipment::getMaterialBatch)
                .filter(Objects::nonNull)
                .toList();
            for (var batch : materialBatches) {
                // 规则：撤销物流受理单时，同步回退批次 shipmentProgress = NONE（NA批次不更新）
                if (batch.getShipmentProgress() != ShipmentProgress.NA) {
                    batch.setShipmentProgress(ShipmentProgress.NONE);
                }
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
                    materialReceiptRepository.save(receipt);
                }
            }
        }

        // 规则：物流受理单撤销后，关联的出运委托 shipmentProgress 回退到 PENDING
        for (var request : requests) {
            request.unassignDelivery();
        }
        shipmentOrderRepository.saveAll(requests);

        // 规则：物流受理单撤销后，撤销出货单走货状态并清除关联
        var shipments = bulkShipmentRepository.findByLogisticsAcceptanceId(booking.getId());
        for (var shipment : shipments) {
            shipment.revokeShipment();
            shipment.setLogisticsAcceptanceId(null);
        }
        bulkShipmentRepository.saveAll(shipments);

        booking.setStatus(LogisticsAcceptanceStatus.DRAFT);
        return logisticsAcceptanceConverter.toDto(logisticsAcceptanceRepository.save(booking));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var booking = logisticsAcceptanceRepository.require(id);
        AssertionUtils.must(booking.getStatus() == LogisticsAcceptanceStatus.DRAFT, "只有草稿状态的物流受理单可以删除");
        onBookingDetached(id);
        feeAllocationRepository.deleteByLogisticsAcceptanceId(id);
        logisticsAcceptanceRepository.delete(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsAcceptanceDto addShipmentOrders(Long acceptanceId, List<Long> shipmentOrderIds) {
        var booking = logisticsAcceptanceRepository.require(acceptanceId);
        AssertionUtils.must(booking.getStatus() == LogisticsAcceptanceStatus.DRAFT, "只有草稿状态可添加出运委托");
        if (CollectionUtils.isEmpty(shipmentOrderIds)) {
            return logisticsAcceptanceConverter.toDto(logisticsAcceptanceRepository.require(acceptanceId));
        }
        var existingRequestIds = shipmentOrderRepository.findByLogisticsAcceptanceId(acceptanceId).stream()
            .map(ShipmentOrder::getId)
            .filter(Objects::nonNull)
            .toList();

        // 批量添加校验：本次选择的委托卖方必须一致，并且与物流受理单卖方一致
        var candidateRequests = shipmentOrderIds.stream()
            .filter(Objects::nonNull)
            .filter(id -> !existingRequestIds.contains(id))
            .map(id -> shipmentOrderRepository.findById(id).orElse(null))
            .filter(Objects::nonNull)
            .filter(r -> r.getStatus() == ShipmentOrderStatus.EFFECTIVE)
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
                "该物流受理单涉及多个卖方公司抬头：当前物流受理单卖方为「" + booking.getSellers().getName()
                + "」，本次选择卖方为「" + companyName(distinctSellerCompanyIds.get(0))
                + "」。请检查并拆分物流受理单/委托后再添加。");
        }
        if (booking.getSellers() == null && distinctSellerCompanyIds.size() == 1) {
            booking.setSellers(companyRepository.require(distinctSellerCompanyIds.get(0)));
        }

        for (Long orderId : shipmentOrderIds) {
            if (orderId == null || existingRequestIds.contains(orderId)) continue;
            var order = shipmentOrderRepository.findById(orderId).orElse(null);
            if (order == null || order.getStatus() != ShipmentOrderStatus.EFFECTIVE) continue;
            if (order.getCustomer() == null || booking.getCustomer() == null
                || !Objects.equals(order.getCustomer().getId(), booking.getCustomer().getId())) continue;
            AssertionUtils.must(Objects.equals(order.getGoodType(), booking.getGoodType()), "货物类型与物流受理单不一致");

            resolveSellerCompanyIdFromRequestStrict(order);

            List<BulkShipment> bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
            for (var ship : bulkShipments) {
                ship.setLogisticsAcceptanceId(acceptanceId);
            }
            bulkShipmentRepository.saveAll(bulkShipments);
            order.assignTo(acceptanceId);
            if (booking.getGoodType() == GoodType.MATERIAL) {
                var materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
                for (var ship : materialShipments) {
                    var batch = ship.getMaterialBatch();
                    if (batch != null && batch.getShipmentProgress() != ShipmentProgress.NONE) {
                        batch.setShipmentProgress(ShipmentProgress.ONGOING);
                        materialBatchRepository.save(batch);
                    }
                }
            }
            shipmentOrderRepository.save(order);
        }
        logisticsAcceptanceRepository.save(booking);
        recalcAggregation(acceptanceId);
        return logisticsAcceptanceConverter.toDto(logisticsAcceptanceRepository.findById(acceptanceId).orElseThrow());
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
    private Long resolveSellerCompanyIdFromRequestStrict(ShipmentOrder shipmentOrder) {
        if (shipmentOrder == null || shipmentOrder.getId() == null) return null;
        if (shipmentOrder.getGoodType() == GoodType.MATERIAL) {
            var companyIds = resolveSellerCompanyIdsFromRequest(shipmentOrder);
            if (companyIds.isEmpty()) return null;
            AssertionUtils.must(companyIds.size() == 1, "该出运委托涉及多个采购单公司抬头（卖方不一致），请先拆分委托/物流受理单");
            return companyIds.get(0);
        }
        if (shipmentOrder.getGoodType() == GoodType.BULK) {
            var companyIds = resolveSellerCompanyIdsFromRequest(shipmentOrder);
            if (companyIds.isEmpty()) return null;
            AssertionUtils.must(companyIds.size() == 1, "该出运委托涉及多个加工合同公司抬头（卖方不一致），请先拆分委托/物流受理单");
            return companyIds.get(0);
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsAcceptanceDto removeShipmentOrders(Long acceptanceId, List<Long> orderIds) {
        var booking = logisticsAcceptanceRepository.require(acceptanceId);
        AssertionUtils.must(booking.getStatus() == LogisticsAcceptanceStatus.DRAFT, "只有草稿状态可移除出运委托");
        if (CollectionUtils.isEmpty(orderIds)) {
            return logisticsAcceptanceConverter.toDto(booking);
        }
        for (Long orderId : orderIds) {
            var order = shipmentOrderRepository.findById(orderId).orElse(null);
            if (order == null || !Objects.equals(order.getLogisticsAcceptanceId(), acceptanceId)) continue;
            List<BulkShipment> bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
            for (var ship : bulkShipments) {
                ship.setLogisticsAcceptanceId(null);
            }
            bulkShipmentRepository.saveAll(bulkShipments);
            if (booking.getGoodType() == GoodType.MATERIAL) {
                var materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
                for (var ship : materialShipments) {
                    var batch = ship.getMaterialBatch();
                    if (batch != null && batch.getShipmentProgress() != ShipmentProgress.NA) {
                        batch.setShipmentProgress(ShipmentProgress.NONE);
                        materialBatchRepository.save(batch);
                    }
                }
            }
            order.unassignDelivery();
            shipmentOrderRepository.save(order);
        }
        var remainingRequests = shipmentOrderRepository.findByLogisticsAcceptanceId(acceptanceId);
        if (remainingRequests.isEmpty()) {
            booking.setSellers(null);
            logisticsAcceptanceRepository.save(booking);
        }
        recalcAggregation(acceptanceId);
        return logisticsAcceptanceConverter.toDto(logisticsAcceptanceRepository.require(acceptanceId));
    }

    private void onBookingDetached(Long acceptanceId) {
        var booking = logisticsAcceptanceRepository.findById(acceptanceId).orElse(null);
        var goodType = booking != null ? booking.getGoodType() : null;
        var requests = shipmentOrderRepository.findByLogisticsAcceptanceId(acceptanceId);
        for (var req : requests) {
            var reqId = req.getId();
            if (reqId == null) continue;
            var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(reqId);
            for (var ship : bulkShipments) {
                ship.setLogisticsAcceptanceId(null);
            }
            bulkShipmentRepository.saveAll(bulkShipments);
            if (goodType == GoodType.MATERIAL) {
                var materialShipments = materialShipmentRepository.findByShipmentOrderId(reqId);
                for (var ship : materialShipments) {
                    var batch = ship.getMaterialBatch();
                    if (batch != null && batch.getShipmentProgress() != ShipmentProgress.NA) {
                        batch.setShipmentProgress(ShipmentProgress.NONE);
                        materialBatchRepository.save(batch);
                    }
                }
            }
            req.unassignDelivery();
            shipmentOrderRepository.save(req);
        }
    }

    private void recalcAggregation(Long acceptanceId) {
        var booking = logisticsAcceptanceRepository.require(acceptanceId);
        var requests = shipmentOrderRepository.findByLogisticsAcceptanceId(acceptanceId);
        booking.updateFromRequests(requests);
        // 发票号汇总：直接以物流受理单下的明细数据为准（避免受"物流受理单单据按手册分组"等逻辑影响导致遗漏）
        // - 大货：来自 BulkShipment.invoiceNo
        // - 物料：来自 ShipmentOrder.invoiceNo（物料委托的发票号口径）
        var invoiceNos = Stream.concat(
                bulkShipmentRepository.findByLogisticsAcceptanceId(acceptanceId).stream()
                    .map(BulkShipment::getInvoiceNo),
                requests.stream().map(ShipmentOrder::getInvoiceNo)
            )
            .filter(no -> no != null && !no.isBlank())
            .map(String::trim)
            .distinct()
            .sorted()
            .toList();
        booking.setInvoiceNos(invoiceNos);
        logisticsAcceptanceRepository.save(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsAcceptanceDto updateFees(Long acceptanceId, List<LogisticsFeeDto> feeDtos) {
        var booking = logisticsAcceptanceRepository.require(acceptanceId);
        AssertionUtils.must(booking.getStatus() == LogisticsAcceptanceStatus.DRAFT, "只有草稿状态可维护运输成本预计");

        // 规则：删除运输成本分摊记录（运输成本预计变更后需要重新分摊）
        for (var fee : booking.getFees()) {
            if (fee.getId() != null) {
                feeAllocationRepository.deleteByLogisticsFeeId(fee.getId());
            }
        }

        if (CollectionUtils.isEmpty(feeDtos)) {
            booking.getFees().clear();
            return logisticsAcceptanceConverter.toDto(logisticsAcceptanceRepository.save(booking));
        }
        var existingMap = booking.getFees().stream()
            .filter(f -> f.getId() != null)
            .collect(Collectors.toMap(LogisticsFee::getId, f -> f, (a, b) -> a));
        booking.getFees().clear();
        for (var dto : feeDtos) {
            var fee = dto.getId() != null ? existingMap.get(dto.getId()) : null;
            if (fee == null) {
                fee = new LogisticsFee();
                fee.setLogisticsAcceptance(booking);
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
        return logisticsAcceptanceConverter.toDto(logisticsAcceptanceRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public Optional<LogisticsAcceptanceDto> getById(Long id) {
        return logisticsAcceptanceRepository.findById(id).map(logisticsAcceptanceConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ShipmentOrderDto> listBoundShipmentOrders(Long acceptanceId) {
        return shipmentOrderRepository.findByLogisticsAcceptanceId(acceptanceId).stream()
            .map(shipmentOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ShipmentOrderDto> listAvailableShipmentOrders(Long acceptanceId) {
        var booking = logisticsAcceptanceRepository.findById(acceptanceId).orElse(null);
        if (booking == null || booking.getCustomer() == null || booking.getGoodType() == null) return List.of();
        var goodType = booking.getGoodType();
        var requests = shipmentOrderRepository.findAvailableRequestsForBooking(booking.getCustomer().getId(), List.of(ShipmentOrderStatus.EFFECTIVE), goodType, ShipmentProgress.PENDING);
        return requests.stream()
            .map(shipmentOrderConverter::toDto)
            .toList();
    }

    /**
     * 列表展示用：解析委托涉及的卖方 companyId 列表（允许多值）。
     */
    private List<Long> resolveSellerCompanyIdsFromRequest(ShipmentOrder shipmentOrder) {
        if (shipmentOrder == null || shipmentOrder.getId() == null) return List.of();
        Long orderId = shipmentOrder.getId();
        if (shipmentOrder.getGoodType() == GoodType.MATERIAL) {
            return materialShipmentRepository.findByShipmentOrderId(orderId).stream()
                .map(MaterialShipment::getPurchaseOrder)
                .filter(Objects::nonNull)
                .map(c -> c.getCompany() != null ? c.getCompany().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        }
        if (shipmentOrder.getGoodType() == GoodType.BULK) {
            return bulkShipmentRepository.findByShipmentOrderId(orderId).stream()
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
    public List<BulkShipmentDto> listBulkShipments(Long acceptanceId) {
        return bulkShipmentRepository.findByLogisticsAcceptanceId(acceptanceId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialShipmentDto> listMaterialShipments(Long acceptanceId) {
        var orderIds = shipmentOrderRepository.findByLogisticsAcceptanceId(acceptanceId).stream()
            .map(ShipmentOrder::getId)
            .filter(Objects::nonNull)
            .toList();
        if (orderIds.isEmpty()) return List.of();
        return materialShipmentRepository.findByShipmentOrderIdIn(orderIds).stream()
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
    public LogisticsAcceptanceDto allocateShippingCost(Long acceptanceId) {
        var booking = logisticsAcceptanceRepository.require(acceptanceId);
        AssertionUtils.must(booking.getStatus() == LogisticsAcceptanceStatus.DRAFT, "只有草稿状态可执行运输成本分摊");

        feeAllocationRepository.deleteByLogisticsAcceptanceId(acceptanceId);

        if (booking.getGoodType() == GoodType.BULK) {
            logisticsFeeAllocator.allocateForBulkShipments(booking);
        } else if (booking.getGoodType() == GoodType.MATERIAL) {
            logisticsFeeAllocator.allocateForMaterialShipments(booking);
        }

        booking = logisticsAcceptanceRepository.save(booking);
        return logisticsAcceptanceConverter.toDto(booking);
    }

    @Transactional(readOnly = true)
    public List<LogisticsFeeAllocationDto> listFeeAllocations(Long acceptanceId) {
        return feeAllocationRepository.findByLogisticsAcceptanceId(acceptanceId)
            .stream()
            .map(feeAllocationConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<LogisticsFeeAllocationDto> listShipmentFeeAllocations(Long shipmentId) {
        return feeAllocationRepository.findByBulkShipmentId(shipmentId)
            .stream()
            .map(feeAllocationConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<LogisticsFeeAllocationDto> listMaterialShipmentFeeAllocations(Long materialShipmentId) {
        return feeAllocationRepository.findByMaterialShipmentId(materialShipmentId)
            .stream()
            .map(feeAllocationConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Map<Long, List<LogisticsFeeAllocationDto>> listShipmentFeeAllocationsByAcceptance(Long acceptanceId) {
        var shipments = bulkShipmentRepository.findByLogisticsAcceptanceId(acceptanceId);
        if (shipments.isEmpty()) return Map.of();

        var shipmentIds = shipments.stream().map(AbstractDomainRoot::getId).toList();
        var allocations = feeAllocationRepository.findByBulkShipmentIdIn(shipmentIds);

        return allocations.stream()
            .map(feeAllocationConverter::toDto)
            .collect(Collectors.groupingBy(LogisticsFeeAllocationDto::getBulkShipmentId));
    }

    @Transactional(readOnly = true)
    public Map<Long, List<LogisticsFeeAllocationDto>> listMaterialShipmentFeeAllocationsByAcceptance(Long acceptanceId) {
        var orderIds = shipmentOrderRepository.findByLogisticsAcceptanceId(acceptanceId)
            .stream().map(ShipmentOrder::getId).filter(Objects::nonNull).toList();
        if (orderIds.isEmpty()) return Map.of();

        var shipments = materialShipmentRepository.findByShipmentOrderIdIn(orderIds);
        if (shipments.isEmpty()) return Map.of();

        var shipmentIds = shipments.stream().map(AbstractDomainRoot::getId).toList();
        var allocations = feeAllocationRepository.findByMaterialShipmentIdIn(shipmentIds);

        return allocations.stream()
            .map(feeAllocationConverter::toDto)
            .collect(Collectors.groupingBy(LogisticsFeeAllocationDto::getMaterialShipmentId));
    }
}
