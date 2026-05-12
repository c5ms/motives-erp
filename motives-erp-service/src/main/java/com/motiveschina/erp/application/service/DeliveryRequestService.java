package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.application.converter.MaterialBatchConverter;
import com.motiveschina.erp.application.converter.MaterialShipmentConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.application.manager.ShipmentManager;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.query.DeliveryRequestQuery;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.profit.ProfitRateBizType;
import com.motiveschina.erp.domain.sys.profit.ProfitRateRepository;
import com.motiveschina.erp.domain.sys.tax.TaxRateList;
import com.motiveschina.erp.domain.sys.tax.TaxRateProvider;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DeliveryRequestService {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;
    private final ProfitRateRepository profitRateRepository;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final MaterialBatchConverter materialBatchConverter;
    private final PriceCalculator priceCalculator;
    private final TaxRateProvider taxRateProvider;
    private final ShipmentManager shipmentManager;

    @Transactional(readOnly = true)
    public Page<DeliveryRequestDto> query(DeliveryRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(DeliveryRequest.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(DeliveryRequest.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> {
                Subquery<Long> sq = q.subquery(Long.class);
                var bsRoot = sq.from(BulkShipment.class);
                sq.select(bsRoot.get("id"));
                sq.where(b.equal(bsRoot.get(BulkShipment.Fields.deliveryRequestId), root.get("id")),
                    b.like(bsRoot.get(BulkShipment.Fields.invoiceNo), "%" + query.getInvoiceNo() + "%"));
                return b.exists(sq);
            })
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getPortOfLoading()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.portOfLoading), query.getPortOfLoading()))
            .and(StringUtils.isNotBlank(query.getPortOfDestination()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.portOfDestination), query.getPortOfDestination()))
            .and(Objects.nonNull(query.getShipDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), query.getShipDateFrom()))
            .and(Objects.nonNull(query.getShipDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), query.getShipDateTo()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getTradeMode()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.tradeMode), query.getTradeMode()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var subBulk = q.subquery(Long.class);
                var rootBulk = subBulk.from(BulkShipment.class);
                subBulk.select(rootBulk.get("id"));
                subBulk.where(b.equal(rootBulk.get("deliveryRequestId"), root.get("id")),
                    b.like(rootBulk.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                return b.exists(subBulk);
            })
            .getSpec();
        var page = deliveryRequestRepository.findAll(spec, pageable);
        return page.map(deliveryRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto save(DeliveryRequestDto dto) {
        var request = Optional.ofNullable(dto.getId())
            .map(deliveryRequestRepository::require)
            .orElseGet(DeliveryRequest::new);

        if (request.isNew()) {
            AssertionUtils.must(dto.getCustomerId() != null, "客户必填");
            AssertionUtils.must(dto.getSellerId() != null, "卖方必填");
            AssertionUtils.must(dto.getTransportType() != null, "运输方式必填");
            AssertionUtils.must(StringUtils.isNotBlank(dto.getIncoterms()), "价格条款必填");
            request.setCustomer(customerRepository.require(dto.getCustomerId()));
            request.setSeller(companyRepository.require(dto.getSellerId()));
            request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_REQUEST));
            request.setGoodType(dto.getDeliveryType());
            request.setTradeMode(dto.getTradeMode() != null ? dto.getTradeMode() : DeliveryTradeMode.EXPORT);
            request.setStatus(DeliveryRequestStatus.DRAFT);
            request.setIncoterms(dto.getIncoterms());

            // 规则：物料出运场景 buyer 必填
            if (request.getGoodType() == DeliveryGoodType.MATERIAL && request.getTradeMode() == DeliveryTradeMode.EXPORT) {
                AssertionUtils.must(dto.getBuyerId() != null, "物料出运必须设置买方");
            }
        } else {
            AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可修改");
            AssertionUtils.must(dto.getTransportType() != null, "运输方式必填");
        }

        request.setShipDate(dto.getShipDate());
        request.setPortOfLoading(dto.getPortOfLoading());
        request.setPortOfDestination(dto.getPortOfDestination());
        request.setShipper(dto.getShipper());
        request.setConsignee(dto.getConsignee());
        request.setNotifier(dto.getNotifier());
        request.setLoadingContact(dto.getLoadingContact());
        request.setTotalGrossWeight(dto.getTotalGrossWeight());
        request.setTotalNetWeight(dto.getTotalNetWeight());
        request.setTotalCarton(dto.getTotalCarton());
        request.setTotalVolume(dto.getTotalVolume());
        request.setTransportType(dto.getTransportType());
        request.setContainerType(dto.getContainerType());
        request.setContainerQuantity(dto.getContainerQuantity());
        request.setPackingDescription(dto.getPackingDescription());
        request.setPackingSequence(dto.getPackingSequence());
        request.setContainerMode(dto.getContainerMode());
        request.setPrePackingNo(dto.getPrePackingNo());
        request.setActualPackingNo(dto.getActualPackingNo());
        request.setRemark(dto.getRemark());
        request.setTradeMode(dto.getTradeMode());
        request.setSeller(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        request.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        shipmentManager.determineBusinessMode(request);
        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            request.setInvoiceNo(dto.getInvoiceNo());
        }
        var saved = deliveryRequestRepository.save(request);

        // 规则：目的港或船期变化时，重新计算税率、税金
        if ((dto.getPortOfDestination() != null && !dto.getPortOfDestination().equals(request.getPortOfDestination()))
            || (dto.getShipDate() != null && !dto.getShipDate().equals(request.getShipDate()))) {
            recalculateTaxRates(saved);
        }

        return deliveryRequestConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto submit(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可提交");

        // 规则：提交前校验 seller 与合同公司一致
        validateSellerConsistencyBeforeSubmit(request);

        request.submit();
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.canDelete(), "仅草稿可删除");
        var shipments = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        for (var bulkShipment : shipments) {
            bulkShipment.setDeliveryRequestId(null);
        }
        bulkShipmentRepository.saveAll(shipments);

        // 规则：删除物料出运前清除 ReceiptItem 反向关联
        var materialShipments = materialShipmentRepository.findByDeliveryRequestId(requestId);
        List<MaterialBatch> updateList = new ArrayList<>();
        for (var shipment : materialShipments) {
            var receiptItem = shipment.getMaterialBatch();
            if (receiptItem != null && Objects.equals(receiptItem.getMaterialShipment() != null ? receiptItem.getMaterialShipment().getId() : null, shipment.getId())) {
                receiptItem.setMaterialShipment(null);
                updateList.add(receiptItem);
            }
        }
        materialBatchRepository.saveAll(updateList);

        materialShipmentRepository.deleteAll(materialShipments);
        deliveryRequestRepository.delete(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto revoke(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        request.revoke();
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto addBulks(Long requestId, List<Long> bulkShipmentIds) {
        var request = deliveryRequestRepository.require(requestId);
        var requiredIncoterms = getRequiredIncotermsForRequest(requestId);
        var requiredCompanyId = getRequiredCompanyIdForRequest(requestId);
        var bulkShipments = bulkShipmentRepository.findAllById(bulkShipmentIds);

        validateCompanyConsistencyForBulkSelection(requiredCompanyId, bulkShipments);
        validateIncotermsConsistencyForBulkSelection(requiredIncoterms, bulkShipments);
        validateSellerConsistencyForBulkSelection(request.getSeller(), bulkShipments);

        for (var ship : bulkShipments) {
            AssertionUtils.must(ship.getStatus() == BulkShipmentStatus.EFFECTIVE, "只能选择已确认状态的走货计划");
            AssertionUtils.must(ship.getDeliveryRequestId() == null, "只能选择未提交出运委托的走货计划");
            if (requiredIncoterms.isPresent() && !Objects.equals(requiredIncoterms.get(), ship.getIncoterms())) {
                AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），所选走货计划价格条款为：" + (ship.getIncoterms() != null ? ship.getIncoterms() : "未填"));
            }
            var companyId = resolveCompanyId(ship);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选走货计划往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            ship.setDeliveryRequestId(requestId);
            var customer = request.getCustomer();
            if (customer != null) {
                var businessDate = LocalDate.now();
                var profitRateOpt = profitRateRepository
                    .findByCustomerIdAndEffectiveDateAndBizType(customer.getId(), businessDate, ProfitRateBizType.BULK);
                var profitRate = profitRateOpt.orElse(null);
                // 规则：计算成本单价、报关单价、清关单价
                priceCalculator.calculateBulkShipmentPrices(ship, profitRate);
            }
            // 规则：根据目的港国家和船期月份计算税率、税金
            calculateBulkShipmentTax(ship, request);
        }
        bulkShipmentRepository.saveAll(bulkShipments);
        var added = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        request.update(added);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto removeBulk(Long requestId, Long bulkShipmentId) {
        var request = deliveryRequestRepository.require(requestId);
        var bulkShipment = bulkShipmentRepository.require(bulkShipmentId);
        bulkShipment.setDeliveryRequestId(null);
        bulkShipmentRepository.save(bulkShipment);
        var added = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        request.update(added);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulks(Long requestId) {
        return bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableBulkShipments(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        var sellerId = request.getSeller().getId();
        return bulkShipmentRepository.findAvailableBulkShipmentsForDeliveryRequest(request.getCustomer().getId(), sellerId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryRequestDto> getById(Long id) {
        return deliveryRequestRepository.findById(id).map(deliveryRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto updateActualPackingNo(Long requestId, String actualPackingNo) {
        var request = deliveryRequestRepository.require(requestId);
        request.setActualPackingNo(actualPackingNo);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    private Optional<String> getRequiredIncotermsForRequest(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        if (StringUtils.isNotBlank(request.getIncoterms())) {
            return Optional.of(request.getIncoterms());
        }
        var bulkIncoterms = bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(BulkShipment::getIncoterms).filter(StringUtils::isNotBlank);
        var distinct = bulkIncoterms.distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "出运委托中走货计划的价格条款必须一致，当前存在多种：" + String.join("、", distinct));
        }
        return distinct.isEmpty() ? Optional.empty() : Optional.of(distinct.get(0));
    }

    private Optional<Long> getRequiredCompanyIdForRequest(Long requestId) {
        var bulkCompanyIds = bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(this::resolveCompanyId)
            .filter(Objects::nonNull);
        var materialCompanyIds = materialShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(this::resolveCompanyId)
            .filter(Objects::nonNull);
        var distinct = Stream.concat(bulkCompanyIds, materialCompanyIds).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "出运委托中走货计划与采购物料出运的往来账户必须一致，当前存在多个公司抬头：" + companyNames(distinct));
        }
        return distinct.isEmpty() ? Optional.empty() : Optional.of(distinct.get(0));
    }

    private Long resolveCompanyId(BulkShipment ship) {
        if (ship == null) return null;
        var schedule = ship.getProductionSchedule();
        var contract = schedule != null ? schedule.getContract() : null;
        var company = contract != null ? contract.getCompany() : null;
        return company != null ? company.getId() : null;
    }

    private Long resolveCompanyId(MaterialShipment shipment) {
        if (shipment == null) return null;
        var purchaseOrder = shipment.getPurchaseOrder();
        var company = purchaseOrder != null ? purchaseOrder.getCompany() : null;
        return company != null ? company.getId() : null;
    }

    private Long resolveCompanyId(MaterialBatch materialBatch) {
        if (materialBatch == null) return null;
        var purchaseOrderEntry = materialBatch.getPurchaseOrderEntry();
        var purchaseOrder = purchaseOrderEntry != null ? purchaseOrderEntry.getPurchaseOrder() : null;
        var company = purchaseOrder != null ? purchaseOrder.getCompany() : null;
        return company != null ? company.getId() : null;
    }

    private void validateCompanyConsistencyForBulkSelection(Optional<Long> requiredCompanyId, List<BulkShipment> selections) {
        var distinct = selections.stream().map(this::resolveCompanyId).filter(Objects::nonNull).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "本次选择的走货计划涉及多个往来账户（公司抬头不一致），请先拆分选择：" + companyNames(distinct));
        }
        if (requiredCompanyId.isPresent() && !distinct.isEmpty() && !Objects.equals(requiredCompanyId.get(), distinct.get(0))) {
            AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），本次选择为：" + companyNames(distinct));
        }
    }

    private void validateCompanyConsistencyForBatchSelection(Optional<Long> requiredCompanyId, List<MaterialBatch> selections) {
        var distinct = selections.stream().map(this::resolveCompanyId).filter(Objects::nonNull).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "本次选择的收料条目涉及多个往来账户（公司抬头不一致），请先拆分选择：" + companyNames(distinct));
        }
        if (requiredCompanyId.isPresent() && !distinct.isEmpty() && !Objects.equals(requiredCompanyId.get(), distinct.get(0))) {
            AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），本次选择为：" + companyNames(distinct));
        }
    }

    private void validateIncotermsConsistencyForBulkSelection(Optional<String> requiredIncoterms, List<BulkShipment> selections) {
        var distinct = selections.stream().map(BulkShipment::getIncoterms).filter(StringUtils::isNotBlank).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "本次选择的走货计划存在多种价格条款，请先拆分选择：" + String.join("、", distinct));
        }
        if (requiredIncoterms.isPresent() && !distinct.isEmpty() && !Objects.equals(requiredIncoterms.get(), distinct.get(0))) {
            AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），本次选择为：" + String.join("、", distinct));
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
            .collect(Collectors.toMap(Company::getId, c -> c.getName() != null ? c.getName() : String.valueOf(c.getId()), (a, b) -> a));
        return ids.stream().map(id -> map.getOrDefault(id, String.valueOf(id))).collect(Collectors.joining("、"));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto addMaterials(Long requestId, List<Long> materialBatchIds) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可添加物料");
        AssertionUtils.must(request.getGoodType() == DeliveryGoodType.MATERIAL, "仅物料类型委托可添加采购物料");
        var requiredCompanyId = getRequiredCompanyIdForRequest(requestId);
        var materialBatches = materialBatchRepository.findAllById(materialBatchIds);

        validateCompanyConsistencyForBatchSelection(requiredCompanyId, materialBatches);
        validateSellerConsistencyForBatchSelection(request.getSeller(), materialBatches);

        for (var item : materialBatches) {
            // 规则：仅允许待出运状态的批次添加
            AssertionUtils.must(item.getShipmentStatus() == CompleteStatus.PENDING, "批次出运状态不符合要求，仅允许待出运状态的批次");
            var purchaseOrder = item.getPurchaseOrderEntry() != null ? item.getPurchaseOrderEntry().getPurchaseOrder() : null;
            var companyId = resolveCompanyId(item);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选收料条目往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            AssertionUtils.must(!materialShipmentRepository.existsByDeliveryRequestIdAndMaterialBatch_Id(requestId, item.getId()), "收料条目已加入本委托");
            // 规则：全局校验防止重复出运（一个收料批次只能出运1次）
            AssertionUtils.must(!materialShipmentRepository.existsByMaterialBatch_Id(item.getId()), "收料条目已被其他委托出运");
            var shipment = new MaterialShipment();
            shipment.setDeliveryRequestId(requestId);
            shipment.setMaterialBatch(item);
            shipment.setPurchaseOrder(purchaseOrder);
            shipment.setMaterial(item.getMaterial());
            shipment.setSupplier(item.getSupplier());
            shipment.setBulkOrderId(item.getBulkOrder() != null ? item.getBulkOrder().getId() : null);
            shipment.setCustomer(item.getCustomer());
            shipment.setStyle(item.getStyle());
            shipment.setWarehouseNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_SHIPMENT));
            // 规则：出运数量自动填充为发料数量（expectedQty）
            shipment.setShipQuantity(item.getExpectedQty() != null ? item.getExpectedQty() : BigDecimal.ZERO);
            shipment.setCurrency(purchaseOrder != null ? purchaseOrder.getCurrency() : null);
            shipment.setContractUnitPrice(item.getContractUnitPrice());
            shipment.setSettledUnitPrice(item.getSettledUnitPrice());
            var yearMonth = YearMonth.now();
            if (purchaseOrder != null && purchaseOrder.getCurrency() != null) {
                var rateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(
                    yearMonth.getYear(), yearMonth.getMonthValue(), purchaseOrder.getCurrency());
                rateOpt.ifPresent(monthlyExchangeRate -> shipment.setExchangeRate(monthlyExchangeRate.getRate()));
            }
            shipment.tidy();
            materialShipmentRepository.save(shipment);

            // 规则：立即设置反向关联，防止查询时重复显示
            item.setMaterialShipment(shipment);
            // 规则：设置出运状态为进行中
            item.setShipmentStatus(CompleteStatus.ONGOING);
            materialBatchRepository.save(item);

            var customer = request.getCustomer();
            if (customer != null) {
                var businessDate = LocalDate.now();
                var profitRateOpt = profitRateRepository
                    .findByCustomerIdAndEffectiveDateAndBizType(customer.getId(), businessDate, ProfitRateBizType.MATERIAL);
                var profitRate = profitRateOpt.orElse(null);
                // 规则：计算成本单价、报关单价、清关单价
                priceCalculator.calculateMaterialShipmentPrices(shipment, profitRate);
            }

            // 规则：根据目的港国家和船期月份计算税率、税金
            calculateMaterialShipmentTax(shipment, request);

            materialShipmentRepository.save(shipment);
        }
        // 更新收料单的出运状态
        var receiptIds = materialBatches.stream()
            .map(item -> item.getMaterialReceipt() != null ? item.getMaterialReceipt().getId() : null)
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
        var materialShipments = materialShipmentRepository.findByDeliveryRequestId(requestId);
        request.updateFromMaterialShipments(materialShipments);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    /**
     * 从出运委托中删除物料出运（清除关联，允许再次出运）
     * <p>
     * 场景：用户手动删除货物时，清除 ReceiptItem.materialShipment，允许再次出运
     * <br>
     * 规则：已入账物料（isProfitLedgered == true）不能删除，需先撤销入账
     * <br>
     * 规则：清除 ReceiptItem.materialShipment（允许再次出运）
     * </p>
     */
    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto removeMaterialShipment(Long requestId, Long shipmentId) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿状态可删除货物");

        var shipment = materialShipmentRepository.require(shipmentId);
        AssertionUtils.must(Objects.equals(shipment.getDeliveryRequestId(), requestId), "物料不属于此委托");

        // 规则：如果物料已入账（isProfitLedgered == true），不能删除
        AssertionUtils.must(shipment.canProfit(), "物料已入账，不能删除");

        // 规则：清除 ReceiptItem.materialShipment（允许再次出运）
        var receiptItem = shipment.getMaterialBatch();
        MaterialReceipt receiptToUpdate = null;
        if (receiptItem != null && Objects.equals(receiptItem.getMaterialShipment() != null ? receiptItem.getMaterialShipment().getId() : null, shipmentId)) {
            receiptItem.setMaterialShipment(null);
            // 规则：回退出运状态到待出运
            receiptItem.setShipmentStatus(CompleteStatus.PENDING);
            materialBatchRepository.save(receiptItem);
            receiptToUpdate = receiptItem.getMaterialReceipt();
        }

        // 规则：清除 Shipment 的委托关联
        shipment.setDeliveryRequestId(null);
        materialShipmentRepository.save(shipment);

        // 更新收料单的出运状态
        if (receiptToUpdate != null) {
            receiptToUpdate.calculateShipmentStatus();
            materialReceiptRepository.save(receiptToUpdate);
        }

        request.updateFromMaterialShipments(materialShipmentRepository.findByDeliveryRequestId(requestId));
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto removeMaterial(Long requestId, Long materialShipmentId) {
        var request = deliveryRequestRepository.require(requestId);
        var shipment = materialShipmentRepository.require(materialShipmentId);
        AssertionUtils.must(Objects.equals(shipment.getDeliveryRequestId(), requestId), "该物料出运不属于本委托");

        // 规则：清除 ReceiptItem.materialShipment 反向关联
        var receiptItem = shipment.getMaterialBatch();
        MaterialReceipt receiptToUpdate = null;
        if (receiptItem != null && Objects.equals(receiptItem.getMaterialShipment() != null ? receiptItem.getMaterialShipment().getId() : null, materialShipmentId)) {
            receiptItem.setMaterialShipment(null);
            // 规则：回退出运状态到待出运
            receiptItem.setShipmentStatus(CompleteStatus.PENDING);
            materialBatchRepository.save(receiptItem);
            receiptToUpdate = receiptItem.getMaterialReceipt();
        }

        materialShipmentRepository.delete(shipment);

        // 更新收料单的出运状态
        if (receiptToUpdate != null) {
            receiptToUpdate.calculateShipmentStatus();
            materialReceiptRepository.save(receiptToUpdate);
        }

        var materialShipments = materialShipmentRepository.findByDeliveryRequestId(requestId);
        request.updateFromMaterialShipments(materialShipments);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<MaterialShipmentDto> listMaterials(Long requestId) {
        return materialShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(materialShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialBatchDto> listAvailableReceiptItems(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        var sellerId = request.getSeller().getId();
        // 规则：筛选可出运的收料批次（草稿和已生效状态）
        var availableItems = materialBatchRepository.findItemsForShipment(
            List.of(MaterialReceiptStatus.DRAFT, MaterialReceiptStatus.EFFECTIVE),
            CompleteStatus.PENDING,
            sellerId
        );
        var alreadyAddedIds = materialShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(s -> s.getMaterialBatch() != null ? s.getMaterialBatch().getId() : null)
            .filter(Objects::nonNull)
            .toList();
        return availableItems.stream()
            .filter(item -> !alreadyAddedIds.contains(item.getId()))
            .map(materialBatchConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto updateMaterialShipment(Long requestId, List<MaterialShipmentDto> list) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可修改出运数量");
        if (list != null) {
            var materialShipments = materialShipmentRepository.findAllById(list.stream().map(MaterialShipmentDto::getId).filter(Objects::nonNull).toList());
            Map<Long, MaterialShipmentDto> materialShipmentDtoMap = list.stream().filter(dto -> dto.getId() != null).collect(Collectors.toMap(MaterialShipmentDto::getId, Function.identity()));
            for (var shipment : materialShipments) {
                AssertionUtils.must(Objects.equals(shipment.getDeliveryRequestId(), requestId), "该物料出运不属于本委托");
                var dto = materialShipmentDtoMap.get(shipment.getId());
                var qty = dto.getShipQuantity() != null ? dto.getShipQuantity() : BigDecimal.ZERO;
                AssertionUtils.must(qty.compareTo(BigDecimal.ZERO) >= 0, "出运数量不能为负");
                shipment.setHsCode(dto.getHsCode());
                shipment.setSupplierCustoms(Boolean.TRUE.equals(dto.getSupplierCustoms()));
                shipment.setBrand(dto.getBrand());
                shipment.setInlandOrigin(dto.getInlandOrigin());
                shipment.setItemNo(dto.getItemNo());
                shipment.setShipQuantity(qty);
                shipment.setTotalGrossWeight(dto.getTotalGrossWeight());
                shipment.setTotalNetWeight(dto.getTotalNetWeight());
                shipment.setTotalVolume(dto.getTotalVolume());
                shipment.tidy();
            }
            materialShipmentRepository.saveAll(materialShipments);
        }
        var materialShipments = materialShipmentRepository.findByDeliveryRequestId(requestId);
        request.updateFromMaterialShipments(materialShipments);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto updateBulkShipments(Long requestId, List<BulkShipmentDto> list) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可修改走货计划");
        if (list != null) {
            var dtoMap = list.stream()
                .filter(Objects::nonNull)
                .filter(dto -> dto.getId() != null)
                .collect(Collectors.toMap(BulkShipmentDto::getId, Function.identity(), (a, b) -> b));
            if (!dtoMap.isEmpty()) {
                var bulkShipments = bulkShipmentRepository.findAllById(dtoMap.keySet());
                for (BulkShipment bulkShipment : bulkShipments) {
                    AssertionUtils.must(Objects.equals(bulkShipment.getDeliveryRequestId(), requestId), "该走货计划不属于本委托");
                    var dto = dtoMap.get(bulkShipment.getId());
                    if (dto == null) continue;
                    bulkShipment.setBrand(dto.getBrand());
                    bulkShipment.setInlandOrigin(dto.getInlandOrigin());
                    bulkShipment.setItemNo(dto.getItemNo());
                }
                bulkShipmentRepository.saveAll(bulkShipments);
            }
        }
        var added = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        request.update(added);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    private void calculateMaterialShipmentTax(MaterialShipment shipment, DeliveryRequest request) {
        if (request == null || StringUtils.isBlank(request.getPortOfDestination())) return;

        var country = request.getPortOfDestination();
        var taxRates = taxRateProvider.findAll(LocalDate.now(), country);
        var taxRateList = TaxRateList.of(taxRates);

        var totalRate = taxRateList.getTotalRate();
        shipment.setTariffRate(totalRate);
    }

    private void calculateBulkShipmentTax(BulkShipment shipment, DeliveryRequest request) {
        if (request == null || StringUtils.isBlank(request.getPortOfDestination())) return;
        if (shipment.getClearanceUnitPrice() == null) return;
        if (shipment.getShipQuantity() == null || shipment.getShipQuantity() <= 0) return;

        var country = request.getPortOfDestination();
        var taxRates = taxRateProvider.findAll(LocalDate.now(), country);
        var taxRateList = TaxRateList.of(taxRates);

        var totalRate = taxRateList.getTotalRate();
        shipment.setTariffRate(totalRate);

        // 公式：税金 = 清关单价 × 总税率 × 出运数量（成本核算统一用美元）
        var taxAmount = taxRateList.calculateTaxAmount(
            shipment.getClearanceUnitPrice(),
            BigDecimal.valueOf(shipment.getShipQuantity())
        );
        shipment.setTariffAmount(taxAmount);
    }

    private void recalculateTaxRates(DeliveryRequest request) {
        if (request == null || request.getShipDate() == null) return;
        if (StringUtils.isBlank(request.getPortOfDestination())) return;

        var shipDate = request.getShipDate();
        var country = request.getPortOfDestination();
        var taxRates = taxRateProvider.findAll(shipDate, country);
        var taxRateList = TaxRateList.of(taxRates);
        var totalRate = taxRateList.getTotalRate();

        // 规则：重新计算走货计划的税率、税金
        var bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(request.getId());
        for (var shipment : bulkShipments) {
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

        // 规则：重新计算物料出运的税率，税金由 tidy() 自动计算
        var materialShipments = materialShipmentRepository.findByDeliveryRequestId(request.getId());
        for (var shipment : materialShipments) {
            shipment.setTariffRate(totalRate);
        }
        materialShipmentRepository.saveAll(materialShipments);
    }

    /**
     * 校验成衣出货单的加工合同公司与 seller 一致
     */
    private void validateSellerConsistencyForBulkSelection(Company seller, List<BulkShipment> selections) {
        for (var ship : selections) {
            var schedule = ship.getProductionSchedule();
            var contract = schedule.getContract();
            var contractCompany = contract.getCompany();
            if (!Objects.equals(seller.getId(), contractCompany.getId())) {
                AssertionUtils.must(false,
                    "卖方必须与加工合同往来账户一致。当前卖方：" + seller.getName() +
                    "，所选走货计划加工合同往来账户：" + contractCompany.getName());
            }
        }
    }

    /**
     * 校验物料收料条目的采购单公司与 seller 一致
     */
    private void validateSellerConsistencyForBatchSelection(Company seller, List<MaterialBatch> selections) {
        for (var item : selections) {
            var purchaseOrderEntry = item.getPurchaseOrderEntry();
            var purchaseOrder = purchaseOrderEntry.getPurchaseOrder();
            var contractCompany = purchaseOrder.getCompany();
            if (!Objects.equals(seller.getId(), contractCompany.getId())) {
                AssertionUtils.must(false,
                    "卖方必须与物料采购单往来账户一致。当前卖方：" + seller.getName() +
                    "，所选收料条目采购单往来账户：" + contractCompany.getName());
            }
        }
    }

    /**
     * 提交前二次校验 seller 与所有合同公司一致
     */
    private void validateSellerConsistencyBeforeSubmit(DeliveryRequest request) {
        var seller = request.getSeller();

        if (request.getGoodType() == DeliveryGoodType.BULK) {
            var bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(request.getId());
            for (var ship : bulkShipments) {
                var contract = ship.getProductionSchedule().getContract();
                var contractCompany = contract.getCompany();
                if (!Objects.equals(seller.getId(), contractCompany.getId())) {
                    AssertionUtils.must(false,
                        "卖方必须与加工合同往来账户一致。卖方：" + seller.getName() +
                        "，走货计划[" + ship.getNo() + "]加工合同往来账户：" + contractCompany.getName());
                }
            }
        }

        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            var materialShipments = materialShipmentRepository.findByDeliveryRequestId(request.getId());
            for (var shipment : materialShipments) {
                var purchaseOrder = shipment.getPurchaseOrder();
                var contractCompany = purchaseOrder.getCompany();
                if (!Objects.equals(seller.getId(), contractCompany.getId())) {
                    AssertionUtils.must(false,
                        "卖方必须与物料采购单往来账户一致。卖方：" + seller.getName() +
                        "，物料出运[" + shipment.getWarehouseNo() + "]采购单往来账户：" + contractCompany.getName());
                }
            }
        }
    }

    /**
     * 重新计算价格（成本单价、报关单价、清关单价、税率、税金）
     * <p>
     * 场景：成本率配置更新、税率表更新后，用户手动触发重新计算
     * <br>
     * 规则：根据 goodType 自动判断计算物料或大货
     * </p>
     */
    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto recalculatePrices(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);

        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            recalculateMaterialShipmentPrices(request);
        } else {
            recalculateBulkShipmentPrices(request);
        }

        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    /**
     * 重新计算物料出运的价格
     */
    private void recalculateMaterialShipmentPrices(DeliveryRequest request) {
        var customer = request.getCustomer();
        var materialShipments = materialShipmentRepository.findByDeliveryRequestId(request.getId());

        YearMonth yearMonth = YearMonth.now();

        for (var shipment : materialShipments) {
            // 规则：重新设置汇率（原币→美元）
            var purchaseOrder = shipment.getPurchaseOrder();
            if (purchaseOrder != null && purchaseOrder.getCurrency() != null) {
                var rateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(
                    yearMonth.getYear(), yearMonth.getMonthValue(), purchaseOrder.getCurrency());
                rateOpt.ifPresent(monthlyExchangeRate -> shipment.setExchangeRate(monthlyExchangeRate.getRate()));
            }

            // 规则：重新计算成本单价、报关单价、清关单价
            if (customer != null) {
                var businessDate = LocalDate.now();
                var profitRateOpt = profitRateRepository
                    .findByCustomerIdAndEffectiveDateAndBizType(customer.getId(), businessDate, ProfitRateBizType.MATERIAL);
                var profitRate = profitRateOpt.orElse(null);
                priceCalculator.calculateMaterialShipmentPrices(shipment, profitRate);
            }

            // 规则：重新计算税率、税金
            calculateMaterialShipmentTax(shipment, request);
        }

        materialShipmentRepository.saveAll(materialShipments);
        request.updateFromMaterialShipments(materialShipments);
    }

    /**
     * 重新计算大货出运的价格
     */
    private void recalculateBulkShipmentPrices(DeliveryRequest request) {
        var customer = request.getCustomer();
        var bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(request.getId());

        for (var shipment : bulkShipments) {
            // 规则：重新计算成本单价、报关单价、清关单价
            if (customer != null) {
                var businessDate = LocalDate.now();
                var profitRateOpt = profitRateRepository
                    .findByCustomerIdAndEffectiveDateAndBizType(customer.getId(), businessDate, ProfitRateBizType.BULK);
                var profitRate = profitRateOpt.orElse(null);
                priceCalculator.calculateBulkShipmentPrices(shipment, profitRate);
            }

            // 规则：重新计算税率、税金
            calculateBulkShipmentTax(shipment, request);
        }

        bulkShipmentRepository.saveAll(bulkShipments);
        request.update(bulkShipments);
    }
}
