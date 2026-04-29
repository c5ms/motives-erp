package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseReceiptItemConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseShipmentConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseShipmentDto;
import com.motiveschina.erp.application.model.query.DeliveryRequestQuery;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.customer.ProfitRateBizType;
import com.motiveschina.erp.domain.customer.ProfitRateRepository;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.shared.constants.Currency;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.tax.TaxRateList;
import com.motiveschina.erp.domain.sys.tax.TaxRateProvider;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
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
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DeliveryRequestService {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;
    private final ProfitRateRepository profitRateRepository;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final MaterialPurchaseShipmentConverter materialPurchaseShipmentConverter;
    private final MaterialPurchaseReceiptItemConverter receiptItemConverter;
    private final PriceCalculator priceCalculator;
    private final TaxRateProvider taxRateProvider;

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
            AssertionUtils.must(dto.getTransportType() != null, "运输方式必填");
            request.setCustomer(customerRepository.require(dto.getCustomerId()));
            request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_REQUEST));
            request.setGoodType(dto.getDeliveryType());
            request.setTradeMode(dto.getTradeMode() != null ? dto.getTradeMode() : DeliveryTradeMode.EXPORT);
            request.setStatus(DeliveryRequestStatus.DRAFT);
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
            bulkShipmentRepository.save(bulkShipment);
        }
        materialPurchaseShipmentRepository.deleteAll(materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId));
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

        for (var ship : bulkShipments) {
            AssertionUtils.must(ship.getStatus() == BulkShipmentStatus.DRAFT, "只能选择草稿状态的走货计划");
            AssertionUtils.must(ship.getDeliveryRequestId() == null, "只能选择未提出运委托的走货计划");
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
            bulkShipmentRepository.save(ship);
        }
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
        return bulkShipmentRepository.findAvailableBulkShipmentsForDeliveryRequest(request.getCustomer().getId()).stream()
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
        var bulkIncoterms = bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(BulkShipment::getIncoterms).filter(StringUtils::isNotBlank);
        var materialIncoterms = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(MaterialPurchaseShipment::getIncoterms).filter(StringUtils::isNotBlank);
        var distinct = Stream.concat(bulkIncoterms, materialIncoterms).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "出运委托中走货计划与采购物料出运的价格条款必须一致，当前存在多种：" + String.join("、", distinct));
        }
        return distinct.isEmpty() ? Optional.empty() : Optional.of(distinct.get(0));
    }

    private Optional<Long> getRequiredCompanyIdForRequest(Long requestId) {
        var bulkCompanyIds = bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(this::resolveCompanyId)
            .filter(Objects::nonNull);
        var materialCompanyIds = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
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

    private Long resolveCompanyId(MaterialPurchaseShipment shipment) {
        if (shipment == null) return null;
        var contract = shipment.getContract();
        var company = contract != null ? contract.getCompany() : null;
        return company != null ? company.getId() : null;
    }

    private Long resolveCompanyId(MaterialPurchaseReceiptItem item) {
        if (item == null) return null;
        var contractEntry = item.getContractEntry();
        var contract = contractEntry != null ? contractEntry.getContract() : null;
        var company = contract != null ? contract.getCompany() : null;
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

    private void validateCompanyConsistencyForReceiptItemSelection(Optional<Long> requiredCompanyId, List<MaterialPurchaseReceiptItem> selections) {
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

    private void validateIncotermsConsistencyForReceiptItemSelection(Optional<String> requiredIncoterms, List<MaterialPurchaseReceiptItem> selections) {
        var distinct = selections.stream()
            .map(i -> i.getContractEntry() != null && i.getContractEntry().getContract() != null ? i.getContractEntry().getContract().getIncoterms() : null)
            .filter(StringUtils::isNotBlank)
            .distinct()
            .toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "本次选择的收料条目存在多种价格条款，请先拆分选择：" + String.join("、", distinct));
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
    public DeliveryRequestDto addMaterials(Long requestId, List<Long> receiptItemIds) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可添加物料");
        AssertionUtils.must(request.getGoodType() == DeliveryGoodType.MATERIAL, "仅物料类型委托可添加采购物料");
        var requiredIncoterms = getRequiredIncotermsForRequest(requestId);
        var requiredCompanyId = getRequiredCompanyIdForRequest(requestId);
        var receiptItems = receiptItemRepository.findAllById(receiptItemIds);

        validateCompanyConsistencyForReceiptItemSelection(requiredCompanyId, receiptItems);
        validateIncotermsConsistencyForReceiptItemSelection(requiredIncoterms, receiptItems);

        for (var item : receiptItems) {
            var contract = item.getContractEntry() != null ? item.getContractEntry().getContract() : null;
            var contractIncoterms = contract != null ? contract.getIncoterms() : null;
            if (requiredIncoterms.isPresent() && !Objects.equals(requiredIncoterms.get(), contractIncoterms)) {
                AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），所选收料条目合同价格条款为：" + (contractIncoterms != null ? contractIncoterms : "未填"));
            }
            var companyId = resolveCompanyId(item);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选收料条目往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            AssertionUtils.must(!materialPurchaseShipmentRepository.existsByDeliveryRequestIdAndReceiptItem_Id(requestId, item.getId()), "收料条目已加入本委托");
            var shipment = new MaterialPurchaseShipment();
            shipment.setDeliveryRequestId(requestId);
            shipment.setReceiptItem(item);
            shipment.setContract(contract);
            shipment.setIncoterms(contractIncoterms);
            shipment.setMaterial(item.getMaterial());
            shipment.setSupplier(item.getSupplier());
            shipment.setBulkOrderId(item.getBulkOrder() != null ? item.getBulkOrder().getId() : null);
            shipment.setCustomer(item.getCustomer());
            shipment.setStyle(item.getStyle());
            shipment.setWarehouseNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_SHIPMENT));
            shipment.setShipQuantity(item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO);
            shipment.setCurrency(contract != null ? contract.getCurrency() : null);
            shipment.setContractUnitPrice(item.getContractUnitPrice());
            shipment.setSettledUnitPrice(item.getSettledUnitPrice());
            var yearMonth = YearMonth.now();
            if (contract != null && contract.getCurrency() != null) {
                var rateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(
                    yearMonth.getYear(), yearMonth.getMonthValue(), contract.getCurrency());
                rateOpt.ifPresent(monthlyExchangeRate -> shipment.setExchangeRate(monthlyExchangeRate.getRate()));
            }
            var cnyRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(
                yearMonth.getYear(), yearMonth.getMonthValue(), Currency.CNY);
            cnyRateOpt.ifPresent(monthlyExchangeRate -> shipment.setCnyExchangeRate(monthlyExchangeRate.getRate()));
            shipment.tidy();

            var customer = request.getCustomer();
            if (customer != null) {
                var businessDate = LocalDate.now();
                var profitRateOpt = profitRateRepository
                    .findByCustomerIdAndEffectiveDateAndBizType(customer.getId(), businessDate, ProfitRateBizType.MATERIAL);
                var profitRate = profitRateOpt.orElse(null);
                // 规则：计算成本单价、报关单价、清关单价
                priceCalculator.calculateMaterialPurchaseShipmentPrices(shipment, profitRate);
            }

            // 规则：根据目的港国家和船期月份计算税率、税金
            calculateMaterialShipmentTax(shipment, request);

            materialPurchaseShipmentRepository.save(shipment);
        }
        var materialShipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId);
        request.updateFromMaterialShipments(materialShipments);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto removeMaterial(Long requestId, Long materialPurchaseShipmentId) {
        var request = deliveryRequestRepository.require(requestId);
        var shipment = materialPurchaseShipmentRepository.require(materialPurchaseShipmentId);
        AssertionUtils.must(Objects.equals(shipment.getDeliveryRequestId(), requestId), "该物料出运不属于本委托");
        materialPurchaseShipmentRepository.delete(shipment);
        var materialShipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId);
        request.updateFromMaterialShipments(materialShipments);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseShipmentDto> listMaterials(Long requestId) {
        return materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(materialPurchaseShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseReceiptItemDto> listAvailableReceiptItems(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        Set<Long> alreadyAddedItemIds = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(MaterialPurchaseShipment::getReceiptItem)
            .filter(Objects::nonNull)
            .map(AbstractDomainRoot::getId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        var availableItems = receiptItemRepository.findItemsForShipment(MaterialPurchaseReceiptStatus.EFFECTIVE);
        return availableItems.stream()
            .filter(item -> !alreadyAddedItemIds.contains(item.getId()))
            .map(receiptItemConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto updateMaterialShipment(Long requestId, List<MaterialPurchaseShipmentDto> list) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可修改出运数量");
        if (list != null) {
            for (var dto : list) {
                if (dto.getId() == null) continue;
                var shipment = materialPurchaseShipmentRepository.require(dto.getId());
                AssertionUtils.must(Objects.equals(shipment.getDeliveryRequestId(), requestId), "该物料出运不属于本委托");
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
                materialPurchaseShipmentRepository.save(shipment);
            }
        }
        var materialShipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId);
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

    private void calculateMaterialShipmentTax(MaterialPurchaseShipment shipment, DeliveryRequest request) {
        if (request == null || request.getShipDate() == null) return;
        if (StringUtils.isBlank(request.getPortOfDestination())) return;

        var shipDate = request.getShipDate();
        var country = request.getPortOfDestination();
        var taxRates = taxRateProvider.findAll(shipDate, country);
        var taxRateList = TaxRateList.of(taxRates);

        var totalRate = taxRateList.getTotalRate();
        shipment.setCustomsTaxRate(totalRate);

        var taxAmount = taxRateList.calculateTaxAmount(
            shipment.getClearanceUnitPrice(),
            shipment.getShipQuantity()
        );
        shipment.setCustomsTaxAmount(taxAmount);
    }

    private void calculateBulkShipmentTax(BulkShipment shipment, DeliveryRequest request) {
        if (request == null || request.getShipDate() == null) return;
        if (StringUtils.isBlank(request.getPortOfDestination())) return;
        if (shipment.getClearanceUnitPrice() == null) return;
        if (shipment.getShipQuantity() == null || shipment.getShipQuantity() <= 0) return;

        var shipDate = request.getShipDate();
        var country = request.getPortOfDestination();
        var taxRates = taxRateProvider.findAll(shipDate, country);
        var taxRateList = TaxRateList.of(taxRates);

        var totalRate = taxRateList.getTotalRate();
        shipment.setCustomsTaxRate(totalRate);

        // 公式：税金 = 清关单价 × 总税率 × 出运数量（成本核算统一用美元）
        var taxAmount = taxRateList.calculateTaxAmount(
            shipment.getClearanceUnitPrice(),
            BigDecimal.valueOf(shipment.getShipQuantity())
        );
        shipment.setCustomsTaxAmount(taxAmount);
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

        // 规则：重新计算物料出运的税率、税金
        var materialShipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(request.getId());
        for (var shipment : materialShipments) {
            shipment.setCustomsTaxRate(totalRate);
            if (shipment.getClearanceUnitPrice() != null && shipment.getShipQuantity() != null) {
                var taxAmount = taxRateList.calculateTaxAmount(
                    shipment.getClearanceUnitPrice(),
                    shipment.getShipQuantity()
                );
                shipment.setCustomsTaxAmount(taxAmount);
            }
            materialPurchaseShipmentRepository.save(shipment);
        }
    }
}
