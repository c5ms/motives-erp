package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.ExportOrderConverter;
import com.motiveschina.erp.application.converter.MaterialShipmentConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.command.AddMaterialFromContractCommand;
import com.motiveschina.erp.application.model.command.CreateExportOrderFromShipmentOrderCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialShipmentCommand;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntryRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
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
    private final PurchaseOrderEntryRepository purchaseOrderEntryRepository;
    private final PurchaseScheduleRepository purchaseScheduleRepository;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final ExportOrderConverter exportOrderConverter;
    private final ExportOrderService exportOrderService;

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
            order.setStatus(ShipmentOrderStatus.DRAFT);
        } else {
            AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可编辑");
            AssertionUtils.must(Objects.equals(order.getBusinessMode(), dto.getBusinessMode()), "出货类型不可修改");
        }

        if (order.getStatus() == ShipmentOrderStatus.DRAFT) {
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
            order.setDeliveryDate(dto.getDeliveryDate());
            order.setRemark(dto.getRemark());
        }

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
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可删除");
        shipmentOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialPackingDto> saveGoods(Long orderId, List<MaterialPackingDto> goods) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可编辑商品明细");

        var savedGoods = CollectionUtil.emptyIfNull(goods).stream()
            .map(dto -> {
                var good = Optional.ofNullable(dto.getId())
                    .map(materialPackingRepository::require)
                    .orElseGet(MaterialPacking::new);
                if (good.isNew()) {
                    AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "非草稿状态不能新增货物明细");
                }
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
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可删除商品明细");
        CollectionUtil.emptyIfNull(goodIds).forEach(goodId -> {
            var good = materialPackingRepository.require(goodId);
            AssertionUtils.must(good.getShipmentOrder().getId().equals(orderId), "商品明细不属于当前出货单");
            materialPackingRepository.delete(good);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto effect(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可生效");
        var goods = materialPackingRepository.findByShipmentOrderId(id);
        AssertionUtils.must(!goods.isEmpty(), "请添加货物明细");
        order.effect();
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto complete(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.EFFECTIVE, "仅生效状态可标记完成");
        order.complete();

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

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto revoke(Long id) {
        var order = shipmentOrderRepository.require(id);
        var currentStatus = order.getStatus();
        AssertionUtils.must(currentStatus != ShipmentOrderStatus.DRAFT, "草稿不可撤销");

        if (currentStatus == ShipmentOrderStatus.COMPLETED) {
            order.setStatus(ShipmentOrderStatus.EFFECTIVE);
            var exportOrders = exportOrderRepository.findByShipmentOrderId(id);
            for (var exportOrder : exportOrders) {
var materialShipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());
            materialBatchRepository.saveAll(materialShipments.stream()
                .map(ms -> ms.getMaterialBatch())
                .filter(Objects::nonNull)
                .toList());
            }
        } else if (currentStatus == ShipmentOrderStatus.EFFECTIVE) {
            order.setStatus(ShipmentOrderStatus.DRAFT);
        }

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

        var existingExportOrder = exportOrderRepository.findByShipmentOrderId(shipmentOrder.getId());
        AssertionUtils.must(existingExportOrder.isEmpty(), "已存在出口单，禁止添加物料出货，请联系关务退单");

        return CollectionUtil.emptyIfNull(command.getItems()).stream()
            .map(item -> {
                var schedule = purchaseScheduleRepository.require(item.getPurchaseScheduleId());
                var entry = schedule.getPurchaseOrderEntry();
                var purchaseOrder = schedule.getPurchaseOrder();
                var materialRequest = schedule.getRequest();

                AssertionUtils.must(purchaseOrder != null && purchaseOrder.getStatus() == PurchaseOrderStatus.EFFECTIVE, "合同未生效");

                var batch = new MaterialBatch();
                batch.setPurchaseOrderEntry(entry);
                batch.setMaterialRequest(materialRequest);
                batch.setMaterial(schedule.getMaterial());
                batch.setSupplier(schedule.getSupplier());
                batch.setCustomer(schedule.getCustomer());
                batch.setStyle(schedule.getStyle());
                batch.setBulkOrder(schedule.getBulkOrder());
                batch.setBulkMaterial(schedule.getBulkMaterial());
                batch.setCompany(purchaseOrder.getCompany());
                batch.setExpectedQty(item.getExportQuantity());
                batch.setContractUnitPrice(schedule.getUnitPrice());
                batch.setPurchaseCurrency(schedule.getCurrency());
                if (materialRequest != null) {
                    batch.setReceiveFactory(materialRequest.getFactory());
                    batch.setProductionSchedule(materialRequest.getProductionSchedule());
                }
                var savedBatch = materialBatchRepository.save(batch);

                var shipment = new MaterialShipment();
                shipment.setShipmentOrderId(shipmentOrder.getId());
                shipment.setMaterialBatch(savedBatch);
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

                savedBatch.setMaterialShipment(savedShipment);
                materialBatchRepository.save(savedBatch);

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
                var availableQty = entry.getPurchaseQty().subtract(entry.getSettledQty() != null ? entry.getSettledQty() : BigDecimal.ZERO);
                AssertionUtils.must(command.getExportQuantity().compareTo(availableQty) <= 0, "出货数量超过可用数量");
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
        AssertionUtils.must(shipmentOrder.getStatus() == ShipmentOrderStatus.EFFECTIVE, "只有生效状态的出货单才能创建出口单");

        // 2. 校验出货单未关联出口单
        var existingExportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrderId);
        AssertionUtils.must(existingExportOrders.isEmpty(), "该出货单已存在出口单，不能重复创建");

        // 3. 创建出口单实体
        var exportOrder = new ExportOrder();
        exportOrder.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
        exportOrder.setGoodType(shipmentOrder.getGoodType());
        exportOrder.setStatus(ExportOrderStatus.SUBMITTED);
        exportOrder.setShipmentOrder(shipmentOrder);
        exportOrder.setCustomer(shipmentOrder.getBuyerCustomer());
        exportOrder.setSeller(shipmentOrder.getCompany());
        exportOrder.setIncoterms(shipmentOrder.getIncoterms() != null ? shipmentOrder.getIncoterms().name() : null);
        exportOrder.setRemark(command.getRemark());
        exportOrder.determineBusinessMode();

        // 4. 同步更新出货单的出口进展
        shipmentOrder.updateExportProgress(ExportProgress.ONGOING);
        shipmentOrderRepository.save(shipmentOrder);

        // 5. 关联物料出运到出口单
        var materialShipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrderId);
        for (var shipment : materialShipments) {
            shipment.setExportOrderId(exportOrder.getId());
        }
        materialShipmentRepository.saveAll(materialShipments);

        // 6. 保存并返回
        var saved = exportOrderRepository.save(exportOrder);
        return exportOrderConverter.toDto(saved);
    }
}
