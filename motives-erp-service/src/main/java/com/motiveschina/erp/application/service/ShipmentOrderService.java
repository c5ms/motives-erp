package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.ExportOrderConverter;
import com.motiveschina.erp.application.converter.MaterialReceiptConverter;
import com.motiveschina.erp.application.converter.MaterialShipmentConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.command.AddMaterialFromContractCommand;
import com.motiveschina.erp.application.model.command.CreateExportOrderFromShipmentOrderCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialShipmentCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.MaterialBatchStatus;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntryRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentStatus;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderStatus;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipmentRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.MaterialPacking;
import com.motiveschina.erp.domain.shipment.logistics.MaterialPackingRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShipmentOrderService {

    private final ShipmentOrderRepository shipmentOrderRepository;
    private final MaterialPackingRepository materialPackingRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final PurchaseOrderEntryRepository purchaseOrderEntryRepository;
    private final PurchaseScheduleRepository purchaseScheduleRepository;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final ExportOrderConverter exportOrderConverter;
    private final MaterialReceiptConverter materialReceiptConverter;
    private final ExportOrderService exportOrderService;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkShipmentConverter bulkShipmentConverter;

    @Transactional(readOnly = true)
    public Page<ShipmentOrderDto> query(ShipmentOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(ShipmentOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getLoadingNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.loadingNo), "%" + query.getLoadingNo() + "%"))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getBuyerType()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.buyerType), query.getBuyerType()))
            .and(Objects.nonNull(query.getConsigneeType()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.consigneeType), query.getConsigneeType()))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.goodType), query.getGoodType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.status), query.getStatus()))
            .and(CollectionUtil.isNotEmpty(query.getStatuses()), (root, q, b) -> root.get(ShipmentOrder.Fields.status).in(query.getStatuses()))
            .getSpec();
        var page = shipmentOrderRepository.findAll(spec, pageable);
        return page.map(shipmentOrderConverter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public List<ShipmentOrderDto> search(String keyword) {
        var spec = Specifications.query(ShipmentOrder.class)
            .and((r, q, b) -> b.or(
                b.like(r.get(ShipmentOrder.Fields.no).as(String.class), "%" + keyword + "%"),
                b.like(r.get(ShipmentOrder.Fields.loadingNo), "%" + keyword + "%"),
                b.like(r.get(ShipmentOrder.Fields.invoiceNo), "%" + keyword + "%")
            ))
            .getSpec();
        var page = shipmentOrderRepository.findAll(spec, PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "id")));
        return page.map(shipmentOrderConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ShipmentOrderDto getById(Long id) {
        var order = shipmentOrderRepository.require(id);
        var dto = shipmentOrderConverter.toDto(order);
        var goods = materialPackingRepository.findByShipmentOrderId(id);
        dto.setGoods(goods.stream().map(shipmentOrderConverter::toPackingDto).toList());
        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto save(ShipmentOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(shipmentOrderRepository::require)
            .orElseGet(ShipmentOrder::new);

        if (order.isNew()) {
            AssertionUtils.must(dto.getBusinessMode() != null, "出货类型必填");
            AssertionUtils.must(dto.getCompanyId() != null, "卖方必填");
            var businessModeConfig = resolveBusinessModeConfig(dto.getBusinessMode());
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
            order.setCompany(companyRepository.require(dto.getCompanyId()));
            order.setBusinessMode(dto.getBusinessMode());
            order.setGoodType(businessModeConfig.goodType);
            order.setBuyerType(businessModeConfig.buyerType);
            order.setConsigneeType(businessModeConfig.consigneeType);
            order.setStatus(ShipmentOrderStatus.PROCESSING);
        } else {
            AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.PROCESSING, "只有出货中可编辑");
            AssertionUtils.must(Objects.equals(order.getBusinessMode(), dto.getBusinessMode()), "出货类型不可修改");
        }

        order.setBuyerType(dto.getBuyerType());
        if (dto.getBuyerType() == BuyerType.CUSTOMER) {
            order.setBuyerCustomer(dto.getBuyerCustomerId() != null ? customerRepository.require(dto.getBuyerCustomerId()) : null);
            order.setBuyerCompany(null);
            order.setBuyerFactory(null);
        } else if (dto.getBuyerType() == BuyerType.COMPANY) {
            order.setBuyerCompany(dto.getBuyerCompanyId() != null ? companyRepository.require(dto.getBuyerCompanyId()) : null);
            order.setBuyerCustomer(null);
            order.setBuyerFactory(null);
        } else if (dto.getBuyerType() == BuyerType.FACTORY) {
            order.setBuyerFactory(dto.getBuyerFactoryId() != null ? factoryRepository.require(dto.getBuyerFactoryId()) : null);
            order.setBuyerCustomer(null);
            order.setBuyerCompany(null);
        }
        order.setConsigneeType(dto.getConsigneeType());
        if (dto.getConsigneeType() == ConsigneeType.CUSTOMER) {
            order.setConsigneeCustomer(dto.getConsigneeCustomerId() != null ? customerRepository.require(dto.getConsigneeCustomerId()) : null);
            order.setConsigneeFactory(null);
        } else if (dto.getConsigneeType() == ConsigneeType.FACTORY) {
            order.setConsigneeFactory(dto.getConsigneeFactoryId() != null ? factoryRepository.require(dto.getConsigneeFactoryId()) : null);
            order.setConsigneeCustomer(null);
        }
        order.setInvoiceNo(dto.getInvoiceNo());
        order.setLoadingNo(dto.getLoadingNo());
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setIncoterms(dto.getIncoterms());
        order.setTransportType(dto.getTransportType());
        order.setShipmentDate(dto.getShipmentDate());
        order.setRemark(dto.getRemark());
        order.setFinalCustomer(dto.getFinalCustomerId() != null ? customerRepository.require(dto.getFinalCustomerId()) : null);

        order.validateBuyer();
        order.validateConsignee();
        order.updateBookingProgress();
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    private BusinessModeConfig resolveBusinessModeConfig(BusinessMode businessMode) {
        switch (businessMode) {
            case MATERIAL_EXPORT_FOR_PRODUCTION:
                return new BusinessModeConfig(GoodType.MATERIAL, BuyerType.COMPANY, ConsigneeType.FACTORY);
            case MATERIAL_EXPORT_FOR_SALE:
                return new BusinessModeConfig(GoodType.MATERIAL, BuyerType.CUSTOMER, ConsigneeType.CUSTOMER);
            case OVERSEAS_BULK_DELIVERY:
                return new BusinessModeConfig(GoodType.BULK, BuyerType.CUSTOMER, ConsigneeType.CUSTOMER);
            case DOMESTIC_BULK_EXPORT:
                return new BusinessModeConfig(GoodType.BULK, BuyerType.COMPANY, ConsigneeType.CUSTOMER);
            default:
                throw new IllegalArgumentException("未知的出货类型: " + businessMode);
        }
    }

    private record BusinessModeConfig(GoodType goodType, BuyerType buyerType, ConsigneeType consigneeType) {}

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "已完成或已关联出口单/订舱单不可删除");

        // 1. 删除关联的物料包装明细
        var packings = materialPackingRepository.findByShipmentOrderId(id);
        if (!packings.isEmpty()) {
            materialPackingRepository.deleteAll(packings);
        }

        // 2. 删除关联的物料出货明细及其批次
        var shipments = materialShipmentRepository.findByShipmentOrderId(id);
        if (!shipments.isEmpty()) {
            // 规则：未报关的物料出货才能删除
            shipments.forEach(shipment -> {
                AssertionUtils.must(shipment.getExportOrderId() == null, "已报关的物料出货不能删除出货单，请联系关务退单");
                if (shipment.getMaterialBatch() != null) {
                    materialBatchRepository.delete(shipment.getMaterialBatch());
                }
            });
            materialShipmentRepository.deleteAll(shipments);
        }

        // 3. 删除出货单
        shipmentOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialPackingDto> saveGoods(Long orderId, List<MaterialPackingDto> goods) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.canEditGoods(), "只有出货中且订舱未完成可编辑货物明细");

        var savedGoods = CollectionUtil.emptyIfNull(goods).stream()
            .map(dto -> {
                var good = Optional.ofNullable(dto.getId())
                    .map(materialPackingRepository::require)
                    .orElseGet(MaterialPacking::new);
                good.setShipmentOrder(order);
                good.setGoodType(dto.getGoodType() != null ? dto.getGoodType() : order.getGoodType());
                good.setPackingUnit(dto.getPackingUnit());
                good.setEstimatedQty(dto.getEstimatedQty());
                good.setEstimatedWeight(dto.getEstimatedWeight());
                good.setEstimatedVolume(dto.getEstimatedVolume());
                good.setActualQty(dto.getActualQty());
                good.setActualWeight(dto.getActualWeight());
                good.setActualVolume(dto.getActualVolume());
                good.setIsStocked(dto.getIsStocked() != null ? dto.getIsStocked() : false);
                good.setResponsiblePerson(dto.getResponsiblePerson());
                good.setSupplier(dto.getSupplierId() != null ? supplierRepository.require(dto.getSupplierId()) : null);
                good.setEstimatedArrivalDate(dto.getEstimatedArrivalDate());
                good.setIsWarehouseFeeOnSite(dto.getIsWarehouseFeeOnSite() != null ? dto.getIsWarehouseFeeOnSite() : false);
                good.setLatestDeliveryDate(dto.getLatestDeliveryDate());
                return materialPackingRepository.save(good);
            })
            .toList();
        return savedGoods.stream().map(shipmentOrderConverter::toPackingDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteGoods(Long orderId, List<Long> goodIds) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.canEditGoods(), "只有出货中且订舱未完成可删除货物明细");
        CollectionUtil.emptyIfNull(goodIds).forEach(goodId -> {
            var good = materialPackingRepository.require(goodId);
            AssertionUtils.must(good.getShipmentOrder().getId().equals(orderId), "货物明细不属于当前出货单");
            materialPackingRepository.delete(good);
        });
    }

    // 规则：完成出货单（出货中→已完成）
    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto complete(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.PROCESSING, "仅出货中可完成");
        order.complete();

        // 规则：生产用料出口自动创建草稿收料单
        if (order.getBusinessMode() == BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION) {
            createDraftReceiptsFromShipment(id);
        }

        var exportOrders = exportOrderRepository.findByShipmentOrderId(id);
        for (var exportOrder : exportOrders) {
            var materialShipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());
            materialBatchRepository.saveAll(materialShipments.stream()
                .map(ms -> ms.getMaterialBatch())
                .filter(Objects::nonNull)
                .toList());
        }

        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    // 规则：撤销出货单（已完成→出货中）
    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto revoke(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.COMPLETED, "只有已完成可撤销");

        // 规则：检查关联收料单状态
        if (order.getBusinessMode() == BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION) {
            checkAndCleanDraftReceipts(id);
        }

        order.revoke();

        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markGoodStocked(Long goodId, Boolean isStocked) {
        var good = materialPackingRepository.require(goodId);
        good.setIsStocked(isStocked);
        materialPackingRepository.save(good);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialShipmentDto> addMaterialsFromContract(AddMaterialFromContractCommand command) {
        var shipmentOrder = shipmentOrderRepository.require(command.getShipmentOrderId());

        // 规则：检查出口单状态，已完成则拒绝添加；待处理则继承关联
        var existingExportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrder.getId());
        final Long exportOrderIdToInherit;
        if (!existingExportOrders.isEmpty()) {
            var exportOrder = existingExportOrders.get(0);
            AssertionUtils.must(exportOrder.getStatus() == ExportOrderStatus.PENDING, "出口单已完成，禁止添加物料出货，请联系关务退单");
            exportOrderIdToInherit = exportOrder.getId();
        } else {
            exportOrderIdToInherit = null;
        }

        // 规则：继承出货单已关联的订舱单（不检查状态）
        final Long bookingIdToInherit = shipmentOrder.getBooking() != null ? shipmentOrder.getBooking().getId() : null;

        return CollectionUtil.emptyIfNull(command.getItems()).stream()
            .map(item -> {
                var schedule = purchaseScheduleRepository.require(item.getPurchaseScheduleId());
                var purchaseOrder = schedule.getPurchaseOrder();
                var materialRequest = schedule.getRequest();

                AssertionUtils.must(purchaseOrder != null && purchaseOrder.getStatus() == PurchaseOrderStatus.EFFECTIVE, "合同未生效");

                var shipment = new MaterialShipment();
                shipment.setShipmentOrderId(shipmentOrder.getId());
                shipment.setExportOrderId(exportOrderIdToInherit);
                shipment.setBookingId(bookingIdToInherit);
                shipment.setPurchaseScheduleId(item.getPurchaseScheduleId());
                shipment.setPurchaseOrder(purchaseOrder);
                shipment.setBulkOrder(schedule.getBulkOrder());
                shipment.setCustomer(schedule.getCustomer());
                shipment.setStyle(schedule.getStyle());
                shipment.setMaterial(schedule.getMaterial());
                shipment.setSupplier(schedule.getSupplier());
                shipment.setCompany(purchaseOrder.getCompany());
                shipment.setReceiveFactory(materialRequest != null ? materialRequest.getFactory() : null);
                shipment.setExportQuantity(item.getExportQuantity());
                shipment.setTotalGrossWeight(item.getTotalGrossWeight());
                shipment.setTotalNetWeight(item.getTotalNetWeight());
                shipment.setTotalVolume(item.getTotalVolume());
                shipment.setTotalPackages(item.getTotalPackages());
                shipment.setPackagingMethod(item.getPackagingMethod());
                shipment.setContractUnitPrice(schedule.getUnitPrice());
                shipment.setPurchaseCurrency(schedule.getCurrency());
                var savedShipment = materialShipmentRepository.save(shipment);

                return materialShipmentConverter.toDto(savedShipment);
            })
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeMaterial(Long materialShipmentId) {
        var shipment = materialShipmentRepository.require(materialShipmentId);
        AssertionUtils.must(shipment.getExportOrderId() == null, "已报关的物料出货不能移除，请联系关务退单");

        var batch = shipment.getMaterialBatch();
        if (batch != null) {
            materialBatchRepository.delete(batch);
        }

        materialShipmentRepository.delete(shipment);
    }

    @Transactional(readOnly = true)
    public List<MaterialShipmentDto> listMaterials(Long shipmentOrderId) {
        var shipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrderId);
        return shipments.stream()
            .map(materialShipmentConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialShipmentDto updateMaterialExports(UpdateMaterialShipmentCommand command) {
        var shipment = materialShipmentRepository.require(command.getId());

        if (command.getExportQuantity() != null) {
            var entry = shipment.getMaterialBatch() != null ? shipment.getMaterialBatch().getPurchaseOrderEntry() : null;
            if (entry != null) {
//                var availableQty = entry.getPurchaseQty().subtract(entry.getSettledQty() != null ? entry.getSettledQty() : BigDecimal.ZERO);
//                AssertionUtils.must(command.getExportQuantity().compareTo(availableQty) <= 0, "出货数量超过可用数量");
            }
            shipment.setExportQuantity(command.getExportQuantity());
        }
        if (command.getTotalGrossWeight() != null) {
            shipment.setTotalGrossWeight(command.getTotalGrossWeight());
        }
        if (command.getTotalNetWeight() != null) {
            shipment.setTotalNetWeight(command.getTotalNetWeight());
        }
        if (command.getTotalVolume() != null) {
            shipment.setTotalVolume(command.getTotalVolume());
        }
        if (command.getTotalPackages() != null) {
            shipment.setTotalPackages(command.getTotalPackages());
        }
        if (command.getPackagingMethod() != null) {
            shipment.setPackagingMethod(command.getPackagingMethod());
        }
        if (command.getBrand() != null) {
            shipment.setBrand(command.getBrand());
        }
        if (command.getInlandOrigin() != null) {
            shipment.setInlandOrigin(command.getInlandOrigin());
        }
        if (command.getHsCode() != null) {
            shipment.setHsCode(command.getHsCode());
        }

        var saved = materialShipmentRepository.save(shipment);
        return materialShipmentConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto createExportOrder(Long shipmentOrderId, CreateExportOrderFromShipmentOrderCommand command) {
        // 1. 校验出货单状态
        var shipmentOrder = shipmentOrderRepository.require(shipmentOrderId);
        AssertionUtils.must(shipmentOrder.getStatus() == ShipmentOrderStatus.PROCESSING, "只有出货中状态的出货单才能创建出口单");

        // 2. 校验出货单未关联出口单
        var existingExportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrderId);
        AssertionUtils.must(existingExportOrders.isEmpty(), "该出货单已存在出口单，不能重复创建");

        // 3. 创建出口单实体并立即保存（获得 ID）
        var exportOrder = new ExportOrder();
        exportOrder.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
        exportOrder.setGoodType(shipmentOrder.getGoodType());
        exportOrder.setStatus(ExportOrderStatus.PENDING);
        exportOrder.setShipmentOrder(shipmentOrder);
        exportOrder.setSeller(shipmentOrder.getCompany());
        exportOrder.setBuyerType(shipmentOrder.getBuyerType());
        exportOrder.setBuyerCustomer(shipmentOrder.getBuyerCustomer());
        exportOrder.setBuyerCompany(shipmentOrder.getBuyerCompany());
        exportOrder.setBuyerFactory(shipmentOrder.getBuyerFactory());
        exportOrder.setFinalCustomer(shipmentOrder.getFinalCustomer());
        exportOrder.setIncoterms(shipmentOrder.getIncoterms() != null ? shipmentOrder.getIncoterms().name() : null);
        exportOrder.setRemark(command.getRemark());
        exportOrder.determineBusinessMode();
        var saved = exportOrderRepository.save(exportOrder);

        // 4. 关联物料出运到出口单（此时 ID 已生成）
        var materialShipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrderId);
        for (var shipment : materialShipments) {
            shipment.setExportOrderId(saved.getId());
        }
        materialShipmentRepository.saveAll(materialShipments);

        // 5. 关联成衣走货计划到出口单
        var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(shipmentOrderId);
        for (var bulk : bulkShipments) {
            bulk.setExportOrderId(saved.getId());
        }
        bulkShipmentRepository.saveAll(bulkShipments);

        // 6. 同步更新出货单的出口进展
        shipmentOrder.updateExportProgress(ExportProgress.PROCESSING);
        shipmentOrderRepository.save(shipmentOrder);

        return exportOrderConverter.toDto(saved);
    }

    // 规则：自动创建草稿收料单（不影响库存）
    private void createDraftReceiptsFromShipment(Long shipmentOrderId) {
        var shipmentOrder = shipmentOrderRepository.require(shipmentOrderId);
        var materialShipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrderId);

        AssertionUtils.must(!materialShipments.isEmpty(), "没有物料出货明细，无法创建收料单");

        var groupedByContract = materialShipments.stream()
            .collect(java.util.stream.Collectors.groupingBy(ms -> ms.getPurchaseOrder()));

        for (var entry : groupedByContract.entrySet()) {
            var purchaseOrder = entry.getKey();
            var shipments = entry.getValue();

            var receipt = new MaterialReceipt();
            receipt.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_RECEIPT));
            receipt.setPurchaseOrder(purchaseOrder);
            receipt.setSupplier(purchaseOrder.getSupplier());
            receipt.setCustomer(purchaseOrder.getCustomer());
            receipt.setCompany(purchaseOrder.getCompany());
            receipt.setMaterialCategory(purchaseOrder.getMaterialCategory());
            receipt.setPurpose(purchaseOrder.getPurpose());
            receipt.setStatus(MaterialReceiptStatus.DRAFT);
            receipt.setBatchDate(java.time.LocalDate.now());
            receipt.setShipmentOrderId(shipmentOrderId);

            for (var shipment : shipments) {
                var schedule = purchaseScheduleRepository.require(shipment.getPurchaseScheduleId());
                var materialRequest = schedule.getRequest();

                var batch = new MaterialBatch();
                batch.setMaterialShipment(shipment);
                batch.setMaterialReceipt(receipt);
                batch.setPurchaseSchedule(schedule);
                batch.setPurchaseOrderEntry(schedule.getPurchaseOrderEntry());
                batch.setMaterialRequest(materialRequest);
                if (materialRequest != null) {
                    batch.setVasBom(materialRequest.getVasBom());
                    batch.setBulkBom(materialRequest.getBulkBom());
                    batch.setBulkMaterial(materialRequest.getBulkMaterial());
                }
                batch.setMaterial(shipment.getMaterial());
                batch.setSupplier(shipment.getSupplier());
                batch.setCustomer(shipment.getCustomer());
                batch.setStyle(shipment.getStyle());
                batch.setCompany(shipment.getCompany());
                batch.setReceiveFactory(shipment.getReceiveFactory());
                batch.setBulkOrder(shipment.getBulkOrder());
                batch.setExpectedQty(shipment.getExportQuantity());
                batch.setReceiveQty(shipment.getExportQuantity());
                batch.setContractUnitPrice(shipment.getContractUnitPrice());
                batch.setPurchaseCurrency(shipment.getPurchaseCurrency());
                batch.setPurchaseTaxRate(purchaseOrder.getTaxRate());
                batch.setStatus(MaterialBatchStatus.PENDING);

                receipt.getItems().add(batch);
                shipment.setMaterialBatch(batch);
            }

            materialReceiptRepository.save(receipt);
            materialShipmentRepository.saveAll(shipments);
        }
    }

    // 规则：检查并清理草稿收料单
    private void checkAndCleanDraftReceipts(Long shipmentOrderId) {
        var receipts = materialReceiptRepository.findByShipmentOrderId(shipmentOrderId);

        if (receipts.isEmpty()) {
            return;
        }

        // 规则：已生效的收料单不能撤销出运单
        var hasEffectiveReceipt = receipts.stream()
            .anyMatch(r -> r.getStatus() == MaterialReceiptStatus.EFFECTIVE);

        AssertionUtils.must(!hasEffectiveReceipt,
            "存在已生效的收料单，无法撤销出运单。请先撤销收料单生效状态。");

        // 规则：已结算的收料单不能撤销出运单
        var hasSettledReceipt = receipts.stream()
            .anyMatch(r -> r.getPurchaseSettlement() != null);

        AssertionUtils.must(!hasSettledReceipt,
            "存在已结算的收料单，无法撤销出运单。");

        // 删除草稿/已撤销的收料单
        receipts.stream()
            .filter(r -> r.getStatus() == MaterialReceiptStatus.DRAFT ||
                        r.getStatus() == MaterialReceiptStatus.CANCELED)
            .forEach(r -> {
                // 清空物料出货的批次关联
                r.getItems().forEach(batch -> {
                    var shipment = batch.getMaterialShipment();
                    if (shipment != null) {
                        shipment.setMaterialBatch(null);
                        materialShipmentRepository.save(shipment);
                    }
                });
                materialReceiptRepository.delete(r);
            });
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long shipmentOrderId) {
        var bulks = bulkShipmentRepository.findByShipmentOrderId(shipmentOrderId);
        return bulks.stream().map(bulkShipmentConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableBulkShipments(Long shipmentOrderId) {
        var order = shipmentOrderRepository.require(shipmentOrderId);
        AssertionUtils.must(order.getGoodType() == GoodType.BULK, "只有大货类型出货单可添加走货计划");
        AssertionUtils.must(order.getFinalCustomer() != null, "出货单最终客户不能为空");
        AssertionUtils.must(order.getShipmentDate() != null, "出货单出货日期不能为空");
        var bulks = bulkShipmentRepository.findAvailableForShipmentOrder(order.getFinalCustomer().getId(), order.getShipmentDate());
        return bulks.stream().map(bulkShipmentConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto addBulkShipments(Long shipmentOrderId, List<Long> bulkIds) {
        var order = shipmentOrderRepository.require(shipmentOrderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.PROCESSING, "只有出货中状态可添加走货计划");
        AssertionUtils.must(order.getGoodType() == GoodType.BULK, "只有大货类型出货单可添加走货计划");
        AssertionUtils.must(order.getFinalCustomer() != null, "出货单最终客户不能为空");
        AssertionUtils.must(order.getShipmentDate() != null, "出货单出货日期不能为空");
        var bulks = bulkShipmentRepository.findAllById(bulkIds);
        for (var bulk : bulks) {
            AssertionUtils.must(bulk.getStatus() == BulkShipmentStatus.EFFECTIVE, "只能选择已确认状态的走货计划");
            AssertionUtils.must(bulk.getShipmentOrderId() == null, "只能选择未绑定出货单的走货计划");
            AssertionUtils.must(bulk.getCustomer().getId().equals(order.getFinalCustomer().getId()), "走货计划客户与出货单最终客户不匹配");
            AssertionUtils.must(bulk.getShipDate().equals(order.getShipmentDate()), "走货计划走货日期与出货单出货日期不匹配");
            bulk.setShipmentOrderId(shipmentOrderId);
        }
bulkShipmentRepository.saveAll(bulks);

// 规则：添加走货计划后，汇总发票号
var allBulks = bulkShipmentRepository.findByShipmentOrderId(shipmentOrderId);
order.updateInvoiceNoFromBulkShipments(allBulks);
shipmentOrderRepository.save(order);

return shipmentOrderConverter.toDto(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto removeBulkShipment(Long shipmentOrderId, Long bulkId) {
        var order = shipmentOrderRepository.require(shipmentOrderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.PROCESSING, "只有出货中状态可移除走货计划");
        var bulk = bulkShipmentRepository.require(bulkId);
        AssertionUtils.must(bulk.getShipmentOrderId() != null && bulk.getShipmentOrderId().equals(shipmentOrderId), "走货计划不属于当前出货单");
        AssertionUtils.must(bulk.getExportOrderId() == null, "已创建出口单的走货计划不能移除，请先在出口单中移除");
bulk.setShipmentOrderId(null);
bulkShipmentRepository.save(bulk);

// 规则：移除走货计划后，重新汇总发票号
var allBulks = bulkShipmentRepository.findByShipmentOrderId(shipmentOrderId);
order.updateInvoiceNoFromBulkShipments(allBulks);
shipmentOrderRepository.save(order);

return shipmentOrderConverter.toDto(order);
    }
}
