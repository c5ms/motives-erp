package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.converter.MaterialConverter;
import com.motiveschina.erp.application.converter.StyleConverter;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.domain.core.model.*;
import com.motiveschina.erp.application.converter.MaterialBatchConverter;
import com.motiveschina.erp.application.converter.MaterialShipmentConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.dto.MissingDeclarationElementDto;
import com.motiveschina.erp.application.model.command.FillDeclarationElementCommand;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderStatus;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptanceRepository;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.BusinessException;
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
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ShipmentOrderService {

    private final ShipmentOrderRepository shipmentOrderRepository;
    private final LogisticsAcceptanceRepository logisticsAcceptanceRepository;
    private final CustomsAcceptanceRepository customsAcceptanceRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final StyleRepository styleRepository;
    private final MaterialRepository materialRepository;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final MaterialBatchConverter materialBatchConverter;
    private final StyleConverter styleConverter;
    private final MaterialConverter materialConverter;
    private final PriceCalculator priceCalculator;

    @Transactional(readOnly = true)
    public Page<ShipmentOrderDto> query(ShipmentOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(ShipmentOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> {
                Subquery<Long> sq = q.subquery(Long.class);
                var bsRoot = sq.from(BulkShipment.class);
                sq.select(bsRoot.get("id"));
                sq.where(b.equal(bsRoot.get(BulkShipment.Fields.shipmentOrderId), root.get("id")),
                    b.like(bsRoot.get(BulkShipment.Fields.invoiceNo), "%" + query.getInvoiceNo() + "%"));
                return b.exists(sq);
            })
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getPortOfLoading()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.portOfLoading), query.getPortOfLoading()))
            .and(StringUtils.isNotBlank(query.getPortOfDestination()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.portOfDestination), query.getPortOfDestination()))
            .and(Objects.nonNull(query.getDeliveryDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(ShipmentOrder.Fields.deliveryDate), query.getDeliveryDateFrom()))
            .and(Objects.nonNull(query.getDeliveryDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(ShipmentOrder.Fields.deliveryDate), query.getDeliveryDateTo()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getCustomsType()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.customsType), query.getCustomsType()))
            .and(Objects.nonNull(query.getCustomsProgress()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.customsProgress), query.getCustomsProgress()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var subBulk = q.subquery(Long.class);
                var rootBulk = subBulk.from(BulkShipment.class);
                subBulk.select(rootBulk.get("id"));
                subBulk.where(b.equal(rootBulk.get("shipmentOrderId"), root.get("id")),
                    b.like(rootBulk.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                return b.exists(subBulk);
            })
            .getSpec();
        var page = shipmentOrderRepository.findAll(spec, pageable);
        return page.map(shipmentOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto save(ShipmentOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(shipmentOrderRepository::require)
            .orElseGet(ShipmentOrder::new);

        if (order.isNew()) {
            AssertionUtils.must(dto.getCustomerId() != null, "客户必填");
            AssertionUtils.must(dto.getSellerId() != null, "往来账户必填");
            AssertionUtils.must(dto.getDeliveryType() != null, "货物类型必填");
            order.setCustomer(customerRepository.require(dto.getCustomerId()));
            order.setSeller(companyRepository.require(dto.getSellerId()));
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
            order.setGoodType(dto.getDeliveryType());
            order.setStatus(ShipmentOrderStatus.DRAFT);
        } else {
            AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可修改");
            AssertionUtils.must(dto.getTransportType() != null, "运输方式必填");
        }

        order.setDeliveryDate(dto.getDeliveryDate());
        order.setCustomsDate(dto.getCustomsDate());
        order.setPortOfLoading(dto.getPortOfLoading());
        order.setPortOfDestination(dto.getPortOfDestination());
        order.setCustomMaster(dto.getCustomMaster());
        order.setIeCustom(dto.getIeCustom());
        order.setDepartureCountry(dto.getDepartureCountry());
        order.setDestinationCountry(dto.getDestinationCountry());
        order.setShipper(dto.getShipper());
        order.setConsignee(dto.getConsignee());
        order.setNotifier(dto.getNotifier());
        order.setLoadingContact(dto.getLoadingContact());
        order.setTotalGrossWeight(dto.getTotalGrossWeight());
        order.setTotalNetWeight(dto.getTotalNetWeight());
        order.setTotalCarton(dto.getTotalCarton());
        order.setTotalVolume(dto.getTotalVolume());
        order.setTransportType(dto.getTransportType());
        order.setContainerType(dto.getContainerType());
        order.setContainerQuantity(dto.getContainerQuantity());
        order.setPackingDescription(dto.getPackingDescription());
        order.setPackingSequence(dto.getPackingSequence());
        order.setContainerMode(dto.getContainerMode());
        order.setPrePackingNo(dto.getPrePackingNo());
        order.setActualPackingNo(dto.getActualPackingNo());
        order.setRemark(dto.getRemark());
        order.setCustomsType(dto.getCustomsType());
        order.setIncoterms(dto.getIncoterms());
        order.setSeller(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        order.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        order.determineBusinessMode();
        if (order.getGoodType() == GoodType.MATERIAL) {
            order.setInvoiceNo(dto.getInvoiceNo());
        }

        // 规则：根据 needCustoms 设置报关状态
        boolean needCustoms = Boolean.TRUE.equals(dto.getNeedCustoms());
        order.setNeedCustoms(needCustoms);

        // 规则：同步所有物料批次的报关状态
        if (!order.isNew()) {
            var materialShipments = materialShipmentRepository.findByShipmentOrderId(order.getId());
            var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(order.getId());

            for (var shipment : materialShipments) {
                var batch = shipment.getMaterialBatch();
                if (batch != null) {
                    batch.setCustomsProgress(needCustoms ? CustomsProgress.PENDING : CustomsProgress.NA);
                }
                if (!needCustoms) {
                    shipment.clearCustomsPrices();
                }
            }
            materialShipmentRepository.saveAll(materialShipments);

            // 规则：根据 needCustoms 判断是否校验价格条款
            if (needCustoms) {
                AssertionUtils.must(StringUtils.isNotBlank(dto.getIncoterms()), "价格条款必填");
            }

            // 规则：根据 needCustoms 设置委托状态
            order.inferProgressFromMaterials(materialShipments);
            order.inferProgressFromBulks(bulkShipments);
        }

        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto submit(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可提交");

        validateRequiredFieldsBeforeSubmit(order);
        validateSellerConsistencyBeforeSubmit(order);

        order.submit();

        // 规则：提交后计算价格（PriceCalculator 内部会判断 customsProgress 和 customsDate）
        var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(order.getId());
        var materialShipments = materialShipmentRepository.findByShipmentOrderId(order.getId());
        priceCalculator.recalculateAllPricesForShipmentOrder(order, bulkShipments, materialShipments);
        bulkShipmentRepository.saveAll(bulkShipments);
        materialShipmentRepository.saveAll(materialShipments);

        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.canDelete(), "仅草稿可删除");
        var shipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
        for (var bulkShipment : shipments) {
            bulkShipment.setShipmentOrderId(null);
        }
        bulkShipmentRepository.saveAll(shipments);

        var materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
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
        shipmentOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto revoke(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);

        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.EFFECTIVE, "仅生效状态可撤销");

        if (order.getLogisticsAcceptanceId() != null) {
            var booking = logisticsAcceptanceRepository.findById(order.getLogisticsAcceptanceId()).orElse(null);
            if (booking != null) {
                throw BusinessException.of("已分配到订舱单【" + booking.getNo() + "】，请先取消分配");
            }
        }

        if (order.getCustomsAcceptanceId() != null) {
            var declaration = customsAcceptanceRepository.findById(order.getCustomsAcceptanceId()).orElse(null);
            if (declaration != null) {
                throw BusinessException.of("已分配到关务受理【" + declaration.getNo() + "】，请先取消分配");
            }
        }

        order.revoke();
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto addBulks(Long orderId, List<Long> bulkShipmentIds) {
        var order = shipmentOrderRepository.require(orderId);
        var requiredIncoterms = getRequiredIncotermsForOrder(orderId);
        var requiredCompanyId = getRequiredCompanyIdForOrder(orderId);
        var bulkShipments = bulkShipmentRepository.findAllById(bulkShipmentIds);

        validateCompanyConsistencyForBulkSelection(requiredCompanyId, bulkShipments);
        validateIncotermsConsistencyForBulkSelection(requiredIncoterms, bulkShipments);

        for (var ship : bulkShipments) {
            AssertionUtils.must(ship.getStatus() == BulkShipmentStatus.EFFECTIVE, "只能选择已确认状态的走货计划");
            AssertionUtils.must(ship.getShipmentOrderId() == null, "只能选择未提交出运委托的走货计划");
            if (requiredIncoterms.isPresent() && !Objects.equals(requiredIncoterms.get(), ship.getIncoterms())) {
                AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），所选走货计划价格条款为：" + (ship.getIncoterms() != null ? ship.getIncoterms() : "未填"));
            }
            var companyId = resolveCompanyId(ship);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选走货计划往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            ship.setShipmentOrderId(orderId);
        }
        bulkShipmentRepository.saveAll(bulkShipments);

        // 规则：添加出货单后，重新计算所有出货单的完整价格
        var allBulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
        var allMaterialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
        priceCalculator.recalculateAllPricesForShipmentOrder(order, allBulkShipments, allMaterialShipments);
        bulkShipmentRepository.saveAll(allBulkShipments);
        materialShipmentRepository.saveAll(allMaterialShipments);

        order.update(allBulkShipments);
        order.inferProgressFromBulks(allBulkShipments);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto removeBulk(Long orderId, Long bulkShipmentId) {
        var order = shipmentOrderRepository.require(orderId);
        var bulkShipment = bulkShipmentRepository.require(bulkShipmentId);
        bulkShipment.setShipmentOrderId(null);
        bulkShipmentRepository.save(bulkShipment);
        var added = bulkShipmentRepository.findByShipmentOrderId(orderId);
        order.update(added);
        order.inferProgressFromBulks(added);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulks(Long orderId) {
        return bulkShipmentRepository.findByShipmentOrderId(orderId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableBulkShipments(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        return bulkShipmentRepository.findAvailableBulkShipmentsForShipmentOrder(order.getCustomer().getId()).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ShipmentOrderDto> getById(Long id) {
        return shipmentOrderRepository.findById(id).map(shipmentOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto updateActualPackingNo(Long orderId, String actualPackingNo) {
        var order = shipmentOrderRepository.require(orderId);
        order.setActualPackingNo(actualPackingNo);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    private Optional<String> getRequiredIncotermsForOrder(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        if (StringUtils.isNotBlank(order.getIncoterms())) {
            return Optional.of(order.getIncoterms());
        }
        var bulkIncoterms = bulkShipmentRepository.findByShipmentOrderId(orderId).stream()
            .map(BulkShipment::getIncoterms).filter(StringUtils::isNotBlank);
        var distinct = bulkIncoterms.distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "出运委托中走货计划的价格条款必须一致，当前存在多种：" + String.join("、", distinct));
        }
        return distinct.isEmpty() ? Optional.empty() : Optional.of(distinct.get(0));
    }

    private Optional<Long> getRequiredCompanyIdForOrder(Long orderId) {
        var bulkCompanyIds = bulkShipmentRepository.findByShipmentOrderId(orderId).stream()
            .map(this::resolveCompanyId)
            .filter(Objects::nonNull);
        var materialCompanyIds = materialShipmentRepository.findByShipmentOrderId(orderId).stream()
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
    public ShipmentOrderDto addMaterials(Long orderId, List<Long> materialBatchIds) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可添加物料");
        AssertionUtils.must(order.getGoodType() == GoodType.MATERIAL, "仅物料类型委托可添加采购物料");
        var requiredCompanyId = getRequiredCompanyIdForOrder(orderId);
        var materialBatches = materialBatchRepository.findAllById(materialBatchIds);

        validateCompanyConsistencyForBatchSelection(requiredCompanyId, materialBatches);

        for (var item : materialBatches) {
            // 规则：仅允许未入库的批次添加
            AssertionUtils.must(item.getMaterialReceipt().getReceiveStatus() == MaterialReceiveStatus.PENDING, "已入库的批次不可添加到委托");
            var purchaseOrder = item.getPurchaseOrderEntry() != null ? item.getPurchaseOrderEntry().getPurchaseOrder() : null;
            var companyId = resolveCompanyId(item);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选收料条目往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            AssertionUtils.must(!materialShipmentRepository.existsByShipmentOrderIdAndMaterialBatch_Id(orderId, item.getId()), "收料条目已加入本委托");
            AssertionUtils.must(!materialShipmentRepository.existsByMaterialBatch_Id(item.getId()), "收料条目已被其他委托出运");
            var shipment = new MaterialShipment();
            shipment.setShipmentOrderId(orderId);
            shipment.setMaterialBatch(item);
            shipment.setPurchaseOrder(purchaseOrder);
            shipment.setMaterial(item.getMaterial());
            shipment.setSupplier(item.getSupplier());
            shipment.setReceiveFactory(item.getReceiveFactory());
            shipment.setBulkOrderId(item.getBulkOrder() != null ? item.getBulkOrder().getId() : null);
            shipment.setCustomer(item.getCustomer());
            shipment.setStyle(item.getStyle());
            shipment.setCompany(item.getCompany());
            shipment.setWarehouseNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_SHIPMENT));
            // 规则：出运数量自动填充为发料数量（expectedQty）
            shipment.setShipQuantity(item.getExpectedQty() != null ? item.getExpectedQty() : BigDecimal.ZERO);
            shipment.setCurrency(item.getPurchaseCurrency());
            shipment.setContractUnitPrice(item.getContractUnitPrice());
            shipment.setSettledUnitPrice(item.getSettledUnitPrice());
            shipment.tidy();
            materialShipmentRepository.save(shipment);

            // 规则：立即设置反向关联，防止查询时重复显示
            item.setMaterialShipment(shipment);
            // 规则：添加到出运委托后，批次状态改为待出运
            item.setShipmentProgress(ShipmentProgress.PENDING);
            // 规则：报关状态由委托的 needCustoms 决定
            item.setCustomsProgress(Boolean.TRUE.equals(order.getNeedCustoms()) ? CustomsProgress.PENDING : CustomsProgress.NA);
            materialBatchRepository.save(item);
        }

        // 规则：添加物料后，重新计算所有出货单的完整价格
        var allMaterialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
        priceCalculator.recalculateAllPricesForShipmentOrder(order, List.of(), allMaterialShipments);
        materialShipmentRepository.saveAll(allMaterialShipments);

        var receiptIds = materialBatches.stream()
            .map(item -> item.getMaterialReceipt() != null ? item.getMaterialReceipt().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        for (var receiptId : receiptIds) {
            var receipt = materialReceiptRepository.findById(receiptId).orElse(null);
            if (receipt != null) {
                materialReceiptRepository.save(receipt);
            }
        }
        order.updateFromMaterialShipments(allMaterialShipments);
        order.inferProgressFromMaterials(allMaterialShipments);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto removeMaterial(Long orderId, Long materialShipmentId) {
        var order = shipmentOrderRepository.require(orderId);
        var shipment = materialShipmentRepository.require(materialShipmentId);
        AssertionUtils.must(Objects.equals(shipment.getShipmentOrderId(), orderId), "该物料出运不属于本委托");

        // 规则：清除 ReceiptItem.materialShipment 反向关联
        var receiptItem = shipment.getMaterialBatch();
        MaterialReceipt receiptToUpdate = null;
        if (receiptItem != null && Objects.equals(receiptItem.getMaterialShipment() != null ? receiptItem.getMaterialShipment().getId() : null, materialShipmentId)) {
            receiptItem.setMaterialShipment(null);
            // 规则：移除出运委托后，批次状态回退到未出运、未报关
            receiptItem.setShipmentProgress(ShipmentProgress.NONE);
            receiptItem.setCustomsProgress(CustomsProgress.NONE);
            materialBatchRepository.save(receiptItem);
            receiptToUpdate = receiptItem.getMaterialReceipt();
        }

        materialShipmentRepository.delete(shipment);

        // 更新收料单的出运状态
        if (receiptToUpdate != null) {
            materialReceiptRepository.save(receiptToUpdate);
        }

        var materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
        order.updateFromMaterialShipments(materialShipments);
        order.inferProgressFromMaterials(materialShipments);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<MaterialShipmentDto> listMaterials(Long orderId) {
        return materialShipmentRepository.findByShipmentOrderId(orderId).stream()
            .map(materialShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialBatchDto> listAvailableReceiptItems(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        var availableItems = materialBatchRepository.findItemsForShipment(
            order.getSeller().getId(),
            order.getCustomer().getId()
        );
        var alreadyAddedIds = materialShipmentRepository.findByShipmentOrderId(orderId).stream()
            .map(s -> s.getMaterialBatch() != null ? s.getMaterialBatch().getId() : null)
            .filter(Objects::nonNull)
            .toList();
        return availableItems.stream()
            .filter(item -> !alreadyAddedIds.contains(item.getId()))
            .map(materialBatchConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto updateMaterialShipment(Long orderId, List<MaterialShipmentDto> list) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可修改出运数量");
        if (list != null) {
            var materialShipments = materialShipmentRepository.findAllById(list.stream().map(MaterialShipmentDto::getId).filter(Objects::nonNull).toList());
            Map<Long, MaterialShipmentDto> materialShipmentDtoMap = list.stream().filter(dto -> dto.getId() != null).collect(Collectors.toMap(MaterialShipmentDto::getId, Function.identity()));
            for (var shipment : materialShipments) {
                AssertionUtils.must(Objects.equals(shipment.getShipmentOrderId(), orderId), "该物料出运不属于本委托");
                var dto = materialShipmentDtoMap.get(shipment.getId());
                var qty = dto.getShipQuantity() != null ? dto.getShipQuantity() : BigDecimal.ZERO;
                AssertionUtils.must(qty.compareTo(BigDecimal.ZERO) >= 0, "出运数量不能为负");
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
        var materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
        order.updateFromMaterialShipments(materialShipments);
        order.inferProgressFromMaterials(materialShipments);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto updateBulkShipments(Long orderId, List<BulkShipmentDto> list) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可修改走货计划");
        if (list != null) {
            var dtoMap = list.stream()
                .filter(Objects::nonNull)
                .filter(dto -> dto.getId() != null)
                .collect(Collectors.toMap(BulkShipmentDto::getId, Function.identity(), (a, b) -> b));
            if (!dtoMap.isEmpty()) {
                var bulkShipments = bulkShipmentRepository.findAllById(dtoMap.keySet());
                for (BulkShipment bulkShipment : bulkShipments) {
                    AssertionUtils.must(Objects.equals(bulkShipment.getShipmentOrderId(), orderId), "该走货计划不属于本委托");
                    var dto = dtoMap.get(bulkShipment.getId());
                    if (dto == null) continue;
                    bulkShipment.setBrand(dto.getBrand());
                    bulkShipment.setInlandOrigin(dto.getInlandOrigin());
                    bulkShipment.setItemNo(dto.getItemNo());
                }
                bulkShipmentRepository.saveAll(bulkShipments);
            }
        }
        var added = bulkShipmentRepository.findByShipmentOrderId(orderId);
        order.update(added);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<MissingDeclarationElementDto> getMissingElements(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        List<MissingDeclarationElementDto> missing = new ArrayList<>();

        if (order.getGoodType() == GoodType.BULK) {
            var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
            var styleIds = bulkShipments.stream()
                .map(s -> s.getStyle() != null ? s.getStyle().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

            for (var style : styleRepository.findAllById(styleIds)) {
                if (StringUtils.isBlank(style.getHsCode()) || StringUtils.isBlank(style.getGdsModelDesc())) {
                    missing.add(styleConverter.toMissingDeclarationElementDto(style));
                }
            }
        } else {
            var materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
            var materialIds = materialShipments.stream()
                .map(s -> s.getMaterial() != null ? s.getMaterial().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

            for (var material : materialRepository.findAllById(materialIds)) {
                if (StringUtils.isBlank(material.getHsCode()) || StringUtils.isBlank(material.getGdsModelDesc())) {
                    missing.add(materialConverter.toMissingDeclarationElementDto(material));
                }
            }
        }

        return missing;
    }

    @Transactional(readOnly = true)
    public List<MissingDeclarationElementDto> getDeclarationElements(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        List<MissingDeclarationElementDto> elements = new ArrayList<>();

        if (order.getGoodType() == GoodType.BULK) {
            var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
            var styleIds = bulkShipments.stream()
                .map(s -> s.getStyle() != null ? s.getStyle().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

            for (var style : styleRepository.findAllById(styleIds)) {
                elements.add(styleConverter.toMissingDeclarationElementDto(style));
            }
        } else {
            var materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
            var materialIds = materialShipments.stream()
                .map(s -> s.getMaterial() != null ? s.getMaterial().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

            for (var material : materialRepository.findAllById(materialIds)) {
                elements.add(materialConverter.toMissingDeclarationElementDto(material));
            }
        }

        return elements;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateElements(Long orderId, List<FillDeclarationElementCommand> commands) {
        for (var cmd : commands) {
            if (cmd.getType() == GoodType.BULK && cmd.getEntityId() != null) {
                var style = styleRepository.require(cmd.getEntityId());
                style.setHsCode(cmd.getHsCode());
                style.setGdsModelDesc(cmd.getGdsModelDesc());
                style.setCustomsUnit(cmd.getCustomsUnit());
                style.setDomesticSource(cmd.getDomesticSource());
                styleRepository.save(style);
            } else if (cmd.getType() == GoodType.MATERIAL && cmd.getEntityId() != null) {
                var material = materialRepository.require(cmd.getEntityId());
                material.setHsCode(cmd.getHsCode());
                material.setGdsModelDesc(cmd.getGdsModelDesc());
                material.setCustomsUnit(cmd.getCustomsUnit());
                material.setDomesticSource(cmd.getDomesticSource());
                materialRepository.save(material);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto recalculatePrices(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getCustomsProgress() == CustomsProgress.PENDING, "无需报关，无需计算价格");
        AssertionUtils.mustNotNull(order.getCustomsDate(), "报关日期为空，无法计算价格");
        var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
        var materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
        priceCalculator.recalculateAllPricesForShipmentOrder(order, bulkShipments, materialShipments);
        bulkShipmentRepository.saveAll(bulkShipments);
        materialShipmentRepository.saveAll(materialShipments);
        return shipmentOrderConverter.toDto(order);
    }

    private void validateRequiredFieldsBeforeSubmit(ShipmentOrder shipmentOrder) {
        if (shipmentOrder.getShipmentProgress() != ShipmentProgress.NA) {
            AssertionUtils.must(shipmentOrder.getTransportType() != null, "需要出运时运输方式必填");
            AssertionUtils.must(shipmentOrder.getDeliveryDate() != null, "需要出运时交付日期必填");
            AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getPortOfLoading()), "需要出运时起运港必填");
            AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getPortOfDestination()), "需要出运时目的港必填");
        }

        if (shipmentOrder.getCustomsProgress() != CustomsProgress.NA && shipmentOrder.getCustomsProgress() != CustomsProgress.NONE) {
            AssertionUtils.must(shipmentOrder.getCustomsType() != null, "需要报关时报关方向必填");
            AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getCustomMaster()), "需要报关时申报地海关必填");
            AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getIeCustom()), "需要报关时进出境海关必填");
            AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getDepartureCountry()), "需要报关时启运国必填");
            AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getDestinationCountry()), "需要报关时目的国必填");
        }

        // 规则：customsProgress == PENDING 时，报关日期必须非空
        if (shipmentOrder.getCustomsProgress() == CustomsProgress.PENDING) {
            AssertionUtils.mustNotNull(shipmentOrder.getCustomsDate(), "报关日期不能为空");
        }
    }

    private void validateSellerConsistencyBeforeSubmit(ShipmentOrder shipmentOrder) {
        var seller = shipmentOrder.getSeller();

        if (shipmentOrder.getGoodType() == GoodType.BULK) {
            var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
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

        if (shipmentOrder.getGoodType() == GoodType.MATERIAL) {
            var materialShipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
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
}
