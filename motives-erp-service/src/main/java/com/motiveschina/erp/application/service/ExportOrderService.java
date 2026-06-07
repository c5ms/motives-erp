package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.*;
import com.motiveschina.erp.application.manager.CustomsManager;
import com.motiveschina.erp.application.manager.LedgerManager;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.application.manager.ProfitManager;
import com.motiveschina.erp.application.model.command.UpdateCustomsInfoCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialCustomsCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialExportCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.ExportOrderQuery;
import com.motiveschina.erp.application.service.support.ExportGenerator;
import com.motiveschina.erp.application.service.support.ShipmentFeeAllocator;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentStatus;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrder;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialExportOrderRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.shipment.material.MaterialExportRepository;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.web.Download;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ExportOrderService {

    private final ExportOrderRepository shipmentOrderRepository;
    private final BulkShipmentOrderRepository exportBulkShipmentOrderRepository;
    private final MaterialExportOrderRepository materialExportOrderRepository;

    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialExportRepository materialExportRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final CompanyRepository companyRepository;
    private final MaterialRepository materialRepository;

    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final ExportOrderConverter shipmentOrderConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final MaterialExportConverter materialExportConverter;
    private final MaterialBatchConverter materialBatchConverter;
    private final MaterialConverter materialConverter;

    private final PriceCalculator priceCalculator;
    private final CustomsManager customsManager;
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
            .and(Objects.nonNull(query.getBuyerCustomerId()), (root, q, b) -> b.equal(root.get(ExportOrder.Fields.buyerCustomer).get("id"), query.getBuyerCustomerId()))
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
        var order = shipmentOrderRepository.require(dto.getId());
        AssertionUtils.must(order.canEditWarehouseFields(), "只有待处理可编辑受理信息");

        order.setExportDate(dto.getExportDate());
        order.setCustomMaster(dto.getCustomMaster());
        order.setIeCustom(dto.getIeCustom());
        order.setDepartureCountry(dto.getDepartureCountry());
        order.setDestinationCountry(dto.getDestinationCountry());
        order.setTradeCountry(dto.getTradeCountry());
        order.setTradeMode(dto.getTradeMode());
        order.setExemptionNature(dto.getExemptionNature());
        order.setRemark(dto.getRemark());

        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.canDelete(), "已完成不可删除");

        // 同步更新出货单的出口进展
        var shipmentOrder = order.getBulkShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.NONE);
            exportBulkShipmentOrderRepository.save(shipmentOrder);
        }
        var materialExportOrder = order.getMaterialExportOrder();
        if (materialExportOrder != null) {
            materialExportOrder.updateExportProgress(ExportProgress.NONE);
            materialExportOrderRepository.save(materialExportOrder);
        }

        var shipments = bulkShipmentRepository.findByExportOrderId(orderId);
        for (var bulkShipment : shipments) {
            bulkShipment.setExportOrderId(null);
        }
        bulkShipmentRepository.saveAll(shipments);

        var materialExports = materialExportRepository.findByExportOrderId(orderId);
        for (var shipment : materialExports) {
            shipment.setExportOrderId(null);
        }
        materialExportRepository.saveAll(materialExports);

        shipmentOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.canCancel(), "已完成或已退单不可退单");

        // 规则：退单不拆 BulkShipment/MaterialExport 链接，仅改状态 + 重置父单出口进展
        var shipmentOrder = order.getBulkShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.REJECTED);
            exportBulkShipmentOrderRepository.save(shipmentOrder);
        }
        var materialExportOrder = order.getMaterialExportOrder();
        if (materialExportOrder != null) {
            materialExportOrder.updateExportProgress(ExportProgress.REJECTED);
            materialExportOrderRepository.save(materialExportOrder);
        }
        order.cancel();
        shipmentOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void activate(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.canActivate(), "只有已退单可激活");

        // 规则：链接完好，恢复父单出口进展 + 状态
        var shipmentOrder = order.getBulkShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.PROCESSING);
            exportBulkShipmentOrderRepository.save(shipmentOrder);
        }
        var materialExportOrder = order.getMaterialExportOrder();
        if (materialExportOrder != null) {
            materialExportOrder.updateExportProgress(ExportProgress.PROCESSING);
            materialExportOrderRepository.save(materialExportOrder);
        }
        order.activate();
        shipmentOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto addBulks(Long orderId, List<Long> bulkShipmentIds) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.isPending(), "只有待处理可添加走货计划");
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
        var allMaterialExports = materialExportRepository.findByExportOrderId(orderId);
        priceCalculator.recalculateAllPricesForExportOrder(order, allBulkShipments, allMaterialExports);
        bulkShipmentRepository.saveAll(allBulkShipments);
        materialExportRepository.saveAll(allMaterialExports);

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
        var buyerCustomer = order.getBuyerCustomer();
        if (buyerCustomer == null) {
            return List.of();
        }
        return bulkShipmentRepository.findAvailableBulkShipmentsForExportOrder(buyerCustomer.getId()).stream()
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
        var materialCompanyIds = materialExportRepository.findByExportOrderId(orderId).stream()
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

    private Long resolveCompanyId(MaterialExport shipment) {
        if (shipment == null) return null;
        var purchaseOrder = shipment.getPurchaseOrder();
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

    @Transactional(readOnly = true)
    public List<MaterialExportDto> listMaterials(Long orderId) {
        return materialExportRepository.findByExportOrderId(orderId).stream()
            .filter(s -> !Boolean.TRUE.equals(s.getIsSupplierSelfDeclaration()))
            .map(materialExportConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto recalculatePrices(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.mustNotNull(order.getExportDate(), "出口日期为空，无法计算价格");
        var bulkShipments = bulkShipmentRepository.findByExportOrderId(orderId);
        var materialExports = materialExportRepository.findByExportOrderId(orderId);
        priceCalculator.recalculateAllPricesForExportOrder(order, bulkShipments, materialExports);
        bulkShipmentRepository.saveAll(bulkShipments);
        materialExportRepository.saveAll(materialExports);
        return shipmentOrderConverter.toDto(order);
    }

    @Transactional(readOnly = true)
    public List<MaterialDto> listCustomsMaterials(Long exportOrderId) {
        var materialExports = materialExportRepository.findByExportOrderId(exportOrderId).stream()
            .filter(s -> !Boolean.TRUE.equals(s.getIsSupplierSelfDeclaration()))
            .toList();
        var materialIds = materialExports.stream()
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

            var shipments = materialExportRepository.findByExportOrderIdAndMaterial_Id(exportOrderId, cmd.getMaterialId());
            for (var shipment : shipments) {
                shipment.setHsCode(cmd.getHsCode());
                materialExportRepository.save(shipment);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMaterialExports(Long exportOrderId, List<UpdateMaterialExportCommand> commands) {
        shipmentOrderRepository.require(exportOrderId);
        for (var cmd : commands) {
            if (cmd.getId() == null) continue;
            var shipment = materialExportRepository.findById(cmd.getId()).orElse(null);
            if (shipment == null) continue;
            if (cmd.getItemNo() != null) {
                shipment.setItemNo(cmd.getItemNo());
            }
            if (cmd.getExportQuantity() != null) {
                shipment.setExportQuantity(cmd.getExportQuantity());
            }
            if (cmd.getBrand() != null) {
                shipment.setBrand(cmd.getBrand());
            }
            if (cmd.getInlandOrigin() != null) {
                shipment.setInlandOrigin(cmd.getInlandOrigin());
            }
            if (cmd.getHsCode() != null) {
                shipment.setHsCode(cmd.getHsCode());
            }
            if (cmd.getTotalGrossWeight() != null) {
                shipment.setTotalGrossWeight(cmd.getTotalGrossWeight());
            }
            if (cmd.getTotalNetWeight() != null) {
                shipment.setTotalNetWeight(cmd.getTotalNetWeight());
            }
            if (cmd.getTotalVolume() != null) {
                shipment.setTotalVolume(cmd.getTotalVolume());
            }
            if (cmd.getTotalPackages() != null) {
                shipment.setTotalPackages(cmd.getTotalPackages());
            }
            if (cmd.getPackagingMethod() != null) {
                shipment.setPackagingMethod(cmd.getPackagingMethod());
            }
            if (cmd.getIsSupplierSelfDeclaration() != null) {
                shipment.setIsSupplierSelfDeclaration(cmd.getIsSupplierSelfDeclaration());
            }
            materialExportRepository.save(shipment);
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

        if (command.getMaterialExports() != null && !command.getMaterialExports().isEmpty()) {
            for (var info : command.getMaterialExports()) {
                var shipment = materialExportRepository.findById(info.getId()).orElse(null);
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
                materialExportRepository.save(shipment);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto complete(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.isPending(), "只有待处理可完成");

        // 1. 创建内部交易台账（国外生产物料出口场景）
        if (order.getGoodType() == GoodType.MATERIAL && order.getBusinessMode() == BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION) {
            ledgerManager.createIntercompanyLedgerForExportOrder(order);
        }

        // 2. 校验复出口物料已分配手册项号
        if (order.getMaterialExportOrder() != null) {
            var materialExports = materialExportRepository.findByExportOrderId(orderId);
            for (var me : materialExports) {
                if (me.getMaterialImport() != null) {
                    AssertionUtils.must(me.getEmlHead() != null && me.getEmlItemNo() != null,
                        "复出口物料" + me.getMaterial().getCode() + "未分配手册项号");
                }
            }
        }

        // 3. 生成利润账
        profitManager.generateProfitLedgers(order);

        order.complete();
        shipmentOrderRepository.save(order);

        // 4. 手册核扣（幂等重算：完成后再 SUM，此时本单已是 COMPLETED）
        var handbooks = new java.util.ArrayList<com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead>();
        handbooks.addAll(bulkShipmentRepository.findDistinctEmlHeadsByExportOrderId(orderId));
        handbooks.addAll(materialExportRepository.findDistinctEmlHeadsByExportOrderId(orderId));
        for (var handbook : handbooks) {
            customsManager.recalculateHandbookUsage(handbook);
            sasNptsEmlHeadRepository.save(handbook);
        }

        // 同步更新出货单的出口进展
        var shipmentOrder = order.getBulkShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.COMPLETED);
            exportBulkShipmentOrderRepository.save(shipmentOrder);
        }
        var materialExportOrder = order.getMaterialExportOrder();
        if (materialExportOrder != null) {
            materialExportOrder.updateExportProgress(ExportProgress.COMPLETED);
            materialExportOrderRepository.save(materialExportOrder);
        }

        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto revoke(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.canRevoke(), "只有已完成可撤销");

        // 1. 删除利润账
        profitManager.revokeProfitLedgers(order);

        // 2. 删除内部交易台账（特定业务模式）
        if (order.getGoodType() == GoodType.MATERIAL && order.getBusinessMode() == BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION) {
            ledgerManager.deleteIntercompanyLedgerForExportOrder(order);
        }

        order.revoke();
        shipmentOrderRepository.save(order);

        // 3. 手册核扣（幂等重算：撤销后再 SUM，本单不再满足 COMPLETED）
        var handbooks = new java.util.ArrayList<com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead>();
        handbooks.addAll(bulkShipmentRepository.findDistinctEmlHeadsByExportOrderId(orderId));
        handbooks.addAll(materialExportRepository.findDistinctEmlHeadsByExportOrderId(orderId));
        for (var handbook : handbooks) {
            customsManager.recalculateHandbookUsage(handbook);
            sasNptsEmlHeadRepository.save(handbook);
        }

        // 4. 同步更新出货单的出口进展
        var shipmentOrder = order.getBulkShipmentOrder();
        if (shipmentOrder != null) {
            shipmentOrder.updateExportProgress(ExportProgress.PROCESSING);
            exportBulkShipmentOrderRepository.save(shipmentOrder);
        }

        return shipmentOrderConverter.toDto(shipmentOrderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public ExportDocumentsDto generateDocuments(Long orderId) {
        var exportOrder = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(exportOrder.getBulkShipmentOrder() != null || exportOrder.getMaterialExportOrder() != null, "未关联出货单，无法生成报关单据");

        var documents = new ExportDocumentsDto();
        documents.setInvoice(exportGenerator.generateExportInvoice(exportOrder));
        documents.setPackingList(exportGenerator.generateExportPackingList(exportOrder));
        documents.setContract(exportGenerator.generateExportContract(exportOrder));
        documents.setDeclaration(exportGenerator.generateExportDeclaration(exportOrder));

        return documents;
    }

    @Transactional(readOnly = true)
    public Download exportDocuments(Long orderId) throws java.io.IOException {
        var exportOrder = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(exportOrder.getBulkShipmentOrder() != null || exportOrder.getMaterialExportOrder() != null, "未关联出货单，无法导出报关单据");

        var workbook = exportGenerator.generateExportExcel(exportOrder);

        var filename = "出口单据_" + (exportOrder.getNo() != null ? exportOrder.getNo().toString() : orderId) + ".xlsx";

        return Download.of(filename, workbook::write);
    }
}
