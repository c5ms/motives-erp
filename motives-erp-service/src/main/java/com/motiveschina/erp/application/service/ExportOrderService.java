package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.*;
import com.motiveschina.erp.application.manager.LedgerManager;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.application.manager.ProfitManager;
import com.motiveschina.erp.domain.core.model.*;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.command.UpdateCustomsInfoCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialCustomsCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialShipmentCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.ExportOrderQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.web.Download;

import java.math.BigDecimal;

import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderStatus;

import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipmentRepository;

import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.motiveschina.erp.framework.utils.AssertionUtils;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ExportOrderService {

    private final ExportOrderRepository shipmentOrderRepository;
    private final ShipmentOrderRepository exportShipmentOrderRepository;

    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final CompanyRepository companyRepository;
    private final MaterialRepository materialRepository;

    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final ExportOrderConverter shipmentOrderConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final MaterialBatchConverter materialBatchConverter;
    private final MaterialConverter materialConverter;

    private final PriceCalculator priceCalculator;
    private final LedgerManager ledgerManager;
    private final ProfitManager profitManager;
    private final ShipmentFeeAllocator shipmentFeeAllocator;
    private final ExportGenerator exportGenerator;

    @Transactional(readOnly = true)
    public Page<ExportOrderDto> query(ExportOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(ExportOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ExportOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> {
                Subquery<Long> sq = q.subquery(Long.class);
                var bsRoot = sq.from(BulkShipment.class);
                sq.select(bsRoot.get("id"));
                sq.where(b.equal(bsRoot.get(BulkShipment.Fields.exportOrderId), root.get("id")),
                    b.like(bsRoot.get(BulkShipment.Fields.invoiceNo), "%" + query.getInvoiceNo() + "%"));
                return b.exists(sq);
            })
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ExportOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ExportOrder.Fields.status), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var subBulk = q.subquery(Long.class);
                var rootBulk = subBulk.from(BulkShipment.class);
                subBulk.select(rootBulk.get("id"));
                subBulk.where(b.equal(rootBulk.get("exportOrderId"), root.get("id")),
                    b.like(rootBulk.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                return b.exists(subBulk);
            })
            .getSpec();
        var page = shipmentOrderRepository.findAll(spec, pageable);
        return page.map(shipmentOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto save(ExportOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(shipmentOrderRepository::require)
            .orElseGet(ExportOrder::new);

        if (order.isNew()) {
            AssertionUtils.must(dto.getSellerId() != null, "往来账户必填");
            AssertionUtils.must(dto.getDeliveryType() != null, "货物类型必填");
            AssertionUtils.must(dto.getShipmentOrderId() != null, "出货单必填");
            ShipmentOrder shipmentOrder = exportShipmentOrderRepository.require(dto.getShipmentOrderId());
            AssertionUtils.must(
                shipmentOrder.getStatus() == ShipmentOrderStatus.EFFECTIVE,
                "只有生效状态的出货单才能创建出口单"
            );
            // 规则：一个 ShipmentOrder 只能创建一个 ExportOrder
            var existingExportOrders = shipmentOrderRepository.findByShipmentOrderId(shipmentOrder.getId());
            AssertionUtils.must(existingExportOrders.isEmpty(), "该出货单已存在出口单，不能重复创建");

            order.setCustomer(shipmentOrder.getBuyerCustomer());
            order.setSeller(companyRepository.require(dto.getSellerId()));
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
            order.setGoodType(dto.getDeliveryType());
            order.setStatus(ExportOrderStatus.DRAFT);
            order.setShipmentOrder(shipmentOrder);

            // 同步更新出货单的出口进展
            shipmentOrder.updateExportProgress(ExportProgress.PENDING);
            exportShipmentOrderRepository.save(shipmentOrder);
        } else {
            AssertionUtils.must(order.getStatus() == ExportOrderStatus.DRAFT, "仅草稿可修改");
        }

        order.setCustomsDate(dto.getCustomsDate());
        order.setCustomMaster(dto.getCustomMaster());
        order.setIeCustom(dto.getIeCustom());
        order.setDepartureCountry(dto.getDepartureCountry());
        order.setDestinationCountry(dto.getDestinationCountry());
        order.setTotalGrossWeight(dto.getTotalGrossWeight());
        order.setTotalNetWeight(dto.getTotalNetWeight());
        order.setTotalCarton(dto.getTotalCarton());
        order.setTotalVolume(dto.getTotalVolume());
        order.setRemark(dto.getRemark());
        order.setIncoterms(dto.getIncoterms());
        order.setSeller(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        order.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        order.determineBusinessMode();

        var saved = shipmentOrderRepository.save(order);

        // 规则：创建 ExportOrder 时，批量设置所有 MaterialShipment 的 exportOrderId
        if (dto.getId() == null && saved.getShipmentOrder() != null) {
            var materialShipments = materialShipmentRepository.findByShipmentOrderId(saved.getShipmentOrder().getId());
            for (var shipment : materialShipments) {
                shipment.setExportOrderId(saved.getId());
            }
            materialShipmentRepository.saveAll(materialShipments);
        }

        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto submit(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ExportOrderStatus.DRAFT, "仅草稿可提交");

        validateRequiredFieldsBeforeSubmit(order);
        validateSellerConsistencyBeforeSubmit(order);

        order.submit();

        var bulkShipments = bulkShipmentRepository.findByExportOrderId(order.getId());
        var materialShipments = materialShipmentRepository.findByExportOrderId(order.getId());
        priceCalculator.recalculateAllPricesForExportOrder(order, bulkShipments, materialShipments);
        bulkShipmentRepository.saveAll(bulkShipments);
        materialShipmentRepository.saveAll(materialShipments);

        // 同步更新出货单的出口进展
        var shipmentOrder = order.getShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.ONGOING);
            exportShipmentOrderRepository.save(shipmentOrder);
        }

        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.canDelete(), "仅草稿可删除");

        // 同步更新出货单的出口进展
        var shipmentOrder = order.getShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.NONE);
            exportShipmentOrderRepository.save(shipmentOrder);
        }

        var shipments = bulkShipmentRepository.findByExportOrderId(orderId);
        for (var bulkShipment : shipments) {
            bulkShipment.setExportOrderId(null);
        }
        bulkShipmentRepository.saveAll(shipments);

        var materialShipments = materialShipmentRepository.findByExportOrderId(orderId);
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
    public ExportOrderDto revoke(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ExportOrderStatus.SUBMITTED, "仅已提交状态可撤销");

        // 1. 撤销利润账
        profitManager.revokeProfitLedgers(order);

        // 2. 撤销内部交易台账（物料出口场景）
        if (order.getGoodType() == GoodType.MATERIAL) {
            ledgerManager.deleteIntercompanyLedgerForExportOrder(order);
        }

        order.revoke();

        // 同步更新出货单的出口进展
        var shipmentOrder = order.getShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.PENDING);
            exportShipmentOrderRepository.save(shipmentOrder);
        }

        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto addBulks(Long orderId, List<Long> bulkShipmentIds) {
        var order = shipmentOrderRepository.require(orderId);
        var requiredIncoterms = getRequiredIncotermsForOrder(orderId);
        var requiredCompanyId = getRequiredCompanyIdForOrder(orderId);
        var bulkShipments = bulkShipmentRepository.findAllById(bulkShipmentIds);

        validateCompanyConsistencyForBulkSelection(requiredCompanyId, bulkShipments);
        validateIncotermsConsistencyForBulkSelection(requiredIncoterms, bulkShipments);

        for (var ship : bulkShipments) {
            AssertionUtils.must(ship.getStatus() == BulkShipmentStatus.EFFECTIVE, "只能选择已确认状态的走货计划");
            AssertionUtils.must(ship.getExportOrderId() == null, "只能选择未提交出口单的走货计划");
            if (requiredIncoterms.isPresent() && !Objects.equals(requiredIncoterms.get(), ship.getIncoterms())) {
                AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），所选走货计划价格条款为：" + (ship.getIncoterms() != null ? ship.getIncoterms() : "未填"));
            }
            var companyId = resolveCompanyId(ship);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选走货计划往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            ship.setExportOrderId(orderId);
        }
        bulkShipmentRepository.saveAll(bulkShipments);

        // 规则：添加出货单后，重新计算所有出货单的完整价格
        var allBulkShipments = bulkShipmentRepository.findByExportOrderId(orderId);
        var allMaterialShipments = materialShipmentRepository.findByExportOrderId(orderId);
        priceCalculator.recalculateAllPricesForExportOrder(order, allBulkShipments, allMaterialShipments);
        bulkShipmentRepository.saveAll(allBulkShipments);
        materialShipmentRepository.saveAll(allMaterialShipments);

        order.update(allBulkShipments);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto removeBulk(Long orderId, Long bulkShipmentId) {
        var order = shipmentOrderRepository.require(orderId);
        var bulkShipment = bulkShipmentRepository.require(bulkShipmentId);
        bulkShipment.setExportOrderId(null);
        bulkShipmentRepository.save(bulkShipment);
        var added = bulkShipmentRepository.findByExportOrderId(orderId);
        order.update(added);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulks(Long orderId) {
        return bulkShipmentRepository.findByExportOrderId(orderId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableBulkShipments(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        return bulkShipmentRepository.findAvailableBulkShipmentsForExportOrder(order.getCustomer().getId()).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ExportOrderDto> getById(Long id) {
        return shipmentOrderRepository.findById(id).map(shipmentOrderConverter::toDto);
    }

    private Optional<String> getRequiredIncotermsForOrder(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        if (StringUtils.isNotBlank(order.getIncoterms())) {
            return Optional.of(order.getIncoterms());
        }
        var bulkIncoterms = bulkShipmentRepository.findByExportOrderId(orderId).stream()
            .map(BulkShipment::getIncoterms).filter(StringUtils::isNotBlank);
        var distinct = bulkIncoterms.distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "出口单中走货计划的价格条款必须一致，当前存在多种：" + String.join("、", distinct));
        }
        return distinct.isEmpty() ? Optional.empty() : Optional.of(distinct.get(0));
    }

    private Optional<Long> getRequiredCompanyIdForOrder(Long orderId) {
        var bulkCompanyIds = bulkShipmentRepository.findByExportOrderId(orderId).stream()
            .map(this::resolveCompanyId)
            .filter(Objects::nonNull);
        var materialCompanyIds = materialShipmentRepository.findByExportOrderId(orderId).stream()
            .map(this::resolveCompanyId)
            .filter(Objects::nonNull);
        var distinct = Stream.concat(bulkCompanyIds, materialCompanyIds).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "出口单中走货计划与采购物料出运的往来账户必须一致，当前存在多个公司抬头：" + companyNames(distinct));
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
    public ExportOrderDto addMaterials(Long orderId, List<Long> materialBatchIds) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ExportOrderStatus.DRAFT, "仅草稿可添加物料");
        AssertionUtils.must(order.getGoodType() == GoodType.MATERIAL, "仅物料类型委托可添加采购物料");
        var requiredCompanyId = getRequiredCompanyIdForOrder(orderId);
        var materialBatches = materialBatchRepository.findAllById(materialBatchIds);

        validateCompanyConsistencyForBatchSelection(requiredCompanyId, materialBatches);

        for (var item : materialBatches) {
            // 规则：仅允许未入库的批次添加
            AssertionUtils.must(item.getStatus() == MaterialBatchStatus.PENDING, "已入库的批次不可添加到委托");
            var purchaseOrder = item.getPurchaseOrderEntry() != null ? item.getPurchaseOrderEntry().getPurchaseOrder() : null;
            var companyId = resolveCompanyId(item);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选收料条目往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            AssertionUtils.must(!materialShipmentRepository.existsByExportOrderIdAndMaterialBatch_Id(orderId, item.getId()), "收料条目已加入本委托");
            AssertionUtils.must(!materialShipmentRepository.existsByMaterialBatch_Id(item.getId()), "收料条目已被其他委托出运");
            var shipment = new MaterialShipment();
            shipment.setExportOrderId(orderId);
            shipment.setMaterialBatch(item);
            shipment.setPurchaseOrder(purchaseOrder);
            shipment.setMaterial(item.getMaterial());
            shipment.setSupplier(item.getSupplier());
            shipment.setReceiveFactory(item.getReceiveFactory());
            shipment.setBulkOrder(item.getBulkOrder());
            shipment.setCustomer(item.getCustomer());
            shipment.setStyle(item.getStyle());
            shipment.setCompany(item.getCompany());
            shipment.setExportQuantity(item.getExpectedQty());
            shipment.setHsCode(item.getMaterial() != null ? item.getMaterial().getHsCode() : null);
            shipment.setPurchaseCurrency(item.getPurchaseCurrency());
            shipment.setContractUnitPrice(item.getContractUnitPrice());
            shipment.setSettledUnitPrice(item.getSettledUnitPrice());
            shipment.tidy();
            materialShipmentRepository.save(shipment);

            // 规则：立即设置反向关联，防止查询时重复显示
            item.setMaterialShipment(shipment);
            materialBatchRepository.save(item);
        }

        // 规则：添加物料后，重新计算所有出货单的完整价格
        var allMaterialShipments = materialShipmentRepository.findByExportOrderId(orderId);
        priceCalculator.recalculateAllPricesForExportOrder(order, List.of(), allMaterialShipments);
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
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto removeMaterial(Long orderId, Long materialShipmentId) {
        var order = shipmentOrderRepository.require(orderId);
        var shipment = materialShipmentRepository.require(materialShipmentId);
        AssertionUtils.must(Objects.equals(shipment.getExportOrderId(), orderId), "该物料出运不属于本委托");

        // 规则：清除 ReceiptItem.materialShipment 反向关联
        var receiptItem = shipment.getMaterialBatch();
        MaterialReceipt receiptToUpdate = null;
        if (receiptItem != null && Objects.equals(receiptItem.getMaterialShipment() != null ? receiptItem.getMaterialShipment().getId() : null, materialShipmentId)) {
            receiptItem.setMaterialShipment(null);
            materialBatchRepository.save(receiptItem);
            receiptToUpdate = receiptItem.getMaterialReceipt();
        }

        materialShipmentRepository.delete(shipment);

        // 更新收料单的出运状态
        if (receiptToUpdate != null) {
            materialReceiptRepository.save(receiptToUpdate);
        }

        var materialShipments = materialShipmentRepository.findByExportOrderId(orderId);
        order.updateFromMaterialShipments(materialShipments);
        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<MaterialShipmentDto> listMaterials(Long orderId) {
        return materialShipmentRepository.findByExportOrderId(orderId).stream()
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
        var alreadyAddedIds = materialShipmentRepository.findByExportOrderId(orderId).stream()
            .map(s -> s.getMaterialBatch() != null ? s.getMaterialBatch().getId() : null)
            .filter(Objects::nonNull)
            .toList();
        return availableItems.stream()
            .filter(item -> !alreadyAddedIds.contains(item.getId()))
            .map(materialBatchConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto recalculatePrices(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.mustNotNull(order.getCustomsDate(), "报关日期为空，无法计算价格");
        var bulkShipments = bulkShipmentRepository.findByExportOrderId(orderId);
        var materialShipments = materialShipmentRepository.findByExportOrderId(orderId);
        priceCalculator.recalculateAllPricesForExportOrder(order, bulkShipments, materialShipments);
        bulkShipmentRepository.saveAll(bulkShipments);
        materialShipmentRepository.saveAll(materialShipments);
        return shipmentOrderConverter.toDto(order);
    }

    private void validateRequiredFieldsBeforeSubmit(ExportOrder exportOrder) {
        // 规则：提交时必须关联出货单
        AssertionUtils.must(exportOrder.getShipmentOrder() != null, "提交时必须关联出货单");
    }

    private void validateSellerConsistencyBeforeSubmit(ExportOrder exportOrder) {
        var seller = exportOrder.getSeller();

        if (exportOrder.getGoodType() == GoodType.BULK) {
            var bulkShipments = bulkShipmentRepository.findByExportOrderId(exportOrder.getId());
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

        if (exportOrder.getGoodType() == GoodType.MATERIAL) {
            var materialShipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());
            for (var shipment : materialShipments) {
                var purchaseOrder = shipment.getPurchaseOrder();
                var contractCompany = purchaseOrder.getCompany();
                if (!Objects.equals(seller.getId(), contractCompany.getId())) {
                    AssertionUtils.must(false,
                        "卖方必须与物料采购单往来账户一致。卖方：" + seller.getName() +
                            "，物料出运[" + shipment.getId() + "]采购单往来账户：" + contractCompany.getName());
                }
            }
        }
    }

    @Transactional(readOnly = true)
    public List<MaterialDto> listCustomsMaterials(Long exportOrderId) {
        var materialShipments = materialShipmentRepository.findByExportOrderId(exportOrderId);
        var materialIds = materialShipments.stream()
            .map(s -> s.getMaterial() != null ? s.getMaterial().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        return materialRepository.findAllById(materialIds).stream()
            .map(materialConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMaterialCustomsInfo(Long exportOrderId, List<UpdateMaterialCustomsCommand> commands) {
        shipmentOrderRepository.require(exportOrderId);
        var now = java.time.LocalDateTime.now();
        for (var cmd : commands) {
            if (cmd.getMaterialId() == null) continue;
            var material = materialRepository.require(cmd.getMaterialId());
            material.setHsCode(cmd.getHsCode());
            material.setGdsModelDesc(cmd.getGdsModelDesc());
            material.setCustomsUnit(cmd.getCustomsUnit());
            material.setCustomsAt(now);
            materialRepository.save(material);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMaterialShipments(Long exportOrderId, List<UpdateMaterialShipmentCommand> commands) {
        shipmentOrderRepository.require(exportOrderId);
        for (var cmd : commands) {
            if (cmd.getId() == null) continue;
            var shipment = materialShipmentRepository.findById(cmd.getId()).orElse(null);
            if (shipment == null) continue;
            shipment.setExportQuantity(cmd.getExportQuantity());
            shipment.setBrand(cmd.getBrand());
            shipment.setInlandOrigin(cmd.getInlandOrigin());
            shipment.setHsCode(cmd.getHsCode());
            shipment.setTotalGrossWeight(cmd.getTotalGrossWeight());
            shipment.setTotalNetWeight(cmd.getTotalNetWeight());
            shipment.setTotalVolume(cmd.getTotalVolume());
            shipment.setTotalPackages(cmd.getTotalPackages());
            shipment.setPackagingMethod(cmd.getPackagingMethod());
            materialShipmentRepository.save(shipment);
        }
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long exportOrderId) {
        return bulkShipmentRepository.findByExportOrderId(exportOrderId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCustomsInfo(UpdateCustomsInfoCommand command) {
        if (command.getBulkShipments() != null && !command.getBulkShipments().isEmpty()) {
            for (var info : command.getBulkShipments()) {
                var shipment = bulkShipmentRepository.findById(info.getId()).orElse(null);
                if (shipment == null) continue;
                shipment.setItemNo(info.getItemNo());
                if (info.getEmlHeadId() != null) {
                    shipment.setEmlHead(sasNptsEmlHeadRepository.findById(info.getEmlHeadId()).orElse(null));
                } else {
                    shipment.setEmlHead(null);
                }
                shipment.setEmlItemNo(info.getEmlItemNo());
                bulkShipmentRepository.save(shipment);
            }
        }

        if (command.getMaterialShipments() != null && !command.getMaterialShipments().isEmpty()) {
            for (var info : command.getMaterialShipments()) {
                var shipment = materialShipmentRepository.findById(info.getId()).orElse(null);
                if (shipment == null) continue;
                shipment.setItemNo(info.getItemNo());
                if (info.getEmlHeadId() != null) {
                    shipment.setEmlHead(sasNptsEmlHeadRepository.findById(info.getEmlHeadId()).orElse(null));
                } else {
                    shipment.setEmlHead(null);
                }
                shipment.setEmlItemNo(info.getEmlItemNo());
                shipment.setSplitLabel(info.getSplitLabel());
                shipment.setBrand(info.getBrand());
                shipment.setInlandOrigin(info.getInlandOrigin());
                materialShipmentRepository.save(shipment);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto complete(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ExportOrderStatus.SUBMITTED, "仅已提交状态可完成");

        // 1. 创建内部交易台账（国外生产物料出口场景）
        if (order.getGoodType() == GoodType.MATERIAL && order.getBusinessMode() == BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION) {
            ledgerManager.createIntercompanyLedgerForExportOrder(order);
        }

        // 2. 生成利润账
        profitManager.generateProfitLedgers(order);

        order.complete();

        // 同步更新出货单的出口进展
        var shipmentOrder = order.getShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.COMPLETED);
            exportShipmentOrderRepository.save(shipmentOrder);
        }

        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void allocateFees(Long exportOrderId) {
        var exportOrder = shipmentOrderRepository.require(exportOrderId);
        AssertionUtils.must(exportOrder.getShipmentOrder() != null, "未关联出货单，无法分摊费用");
        AssertionUtils.must(exportOrder.getShipmentOrder().getBooking() != null, "出货单未关联订舱单，无法分摊费用");
        AssertionUtils.must(exportOrder.getStatus() == ExportOrderStatus.DRAFT, "只有草稿状态可执行费用分摊");
        shipmentFeeAllocator.allocate(exportOrder);
    }

    @Transactional(readOnly = true)
    public ExportDocumentsDto generateDocuments(Long orderId) {
        var exportOrder = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(exportOrder.getShipmentOrder() != null, "未关联出货单，无法生成报关单据");

        var shipmentOrder = exportOrder.getShipmentOrder();

        var documents = new ExportDocumentsDto();
        documents.setInvoice(exportGenerator.generateExportInvoice(shipmentOrder));
        documents.setPackingList(exportGenerator.generateExportPackingList(shipmentOrder));
        documents.setContract(exportGenerator.generateExportContract(shipmentOrder));
        documents.setDeclaration(exportGenerator.generateExportDeclaration(shipmentOrder));

        return documents;
    }

    @Transactional(readOnly = true)
    public Download exportDocuments(Long orderId) throws java.io.IOException {
        var exportOrder = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(exportOrder.getShipmentOrder() != null, "未关联出货单，无法导出报关单据");

        var shipmentOrder = exportOrder.getShipmentOrder();
        var workbook = exportGenerator.generateExportExcel(shipmentOrder);

        var filename = "出口单据_" + (exportOrder.getNo() != null ? exportOrder.getNo().toString() : orderId) + ".xlsx";

        return Download.of(filename, os -> workbook.write(os));
    }
}
