package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.ExportOrderConverter;
import com.motiveschina.erp.application.converter.MaterialExportOrderConverter;
import com.motiveschina.erp.application.converter.MaterialReceiptConverter;
import com.motiveschina.erp.application.converter.MaterialExportConverter;
import com.motiveschina.erp.application.converter.ShipmentBookingConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.CustomsManager;
import com.motiveschina.erp.application.model.command.AddMaterialFromContractCommand;
import com.motiveschina.erp.application.model.command.AddMaterialFromImportCommand;
import com.motiveschina.erp.application.model.command.CreateBookingFromBulkShipmentOrderCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialExportCommand;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.AvailableImportDto;
import com.motiveschina.erp.application.model.dto.MaterialExportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialExportDto;
import com.motiveschina.erp.application.model.dto.ShipmentBookingDto;
import com.motiveschina.erp.application.model.query.BulkShipmentOrderQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.MaterialBatchStatus;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrder;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderStatus;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.shipment.material.MaterialExportRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialImportRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialExportBiz;
import com.motiveschina.erp.domain.shipment.material.MaterialExportOrder;
import com.motiveschina.erp.domain.shipment.material.MaterialExportOrderRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialExportOrderStatus;
import com.motiveschina.erp.domain.shipment.material.MaterialPacking;
import com.motiveschina.erp.domain.shipment.material.MaterialPackingRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.brokerage.ShipmentBookingRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ShipmentBookingStatus;
import com.motiveschina.erp.domain.shipment.material.MaterialExportType;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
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
public class MaterialExportOrderService {

    private final MaterialExportOrderRepository materialExportOrderRepository;
    private final MaterialExportRepository materialExportRepository;
    private final MaterialPackingRepository materialPackingRepository;
    private final MaterialImportRepository materialImportRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final PurchaseScheduleRepository purchaseScheduleRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;
    private final MaterialExportOrderConverter materialExportOrderConverter;
    private final MaterialExportConverter materialExportConverter;
    private final MaterialReceiptConverter materialReceiptConverter;
    private final CustomsManager customsManager;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final ShipmentBookingRepository shipmentBookingRepository;
    private final ShipmentBookingConverter shipmentBookingConverter;
    private final ExportOrderRepository exportOrderRepository;
    private final ExportOrderConverter exportOrderConverter;

    @Transactional(readOnly = true)
    public Page<MaterialExportOrderDto> query(BulkShipmentOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialExportOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, b) -> b.equal(root.get("company").get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(CollectionUtil.isNotEmpty(query.getStatuses()), (root, q, b) -> root.get("status").in(query.getStatuses()))
            .getSpec();
        return materialExportOrderRepository.findAll(spec, pageable).map(materialExportOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialExportOrderDto> search(String keyword) {
        var spec = Specifications.query(MaterialExportOrder.class)
            .and((r, q, b) -> b.or(b.like(r.get("no").as(String.class), "%" + keyword + "%"), b.like(r.get("invoiceNo"), "%" + keyword + "%"), b.like(r.get("loadingNo"), "%" + keyword + "%")))
            .getSpec();
        return materialExportOrderRepository.findAll(spec, PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "id"))).map(materialExportOrderConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public MaterialExportOrderDto getById(Long id) {
        var order = materialExportOrderRepository.require(id);
        var dto = materialExportOrderConverter.toDto(order);
        dto.setGoods(materialPackingRepository.findByMaterialExportOrderId(id).stream().map(this::toPackingDto).toList());
        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialExportOrderDto save(MaterialExportOrderDto dto) {
        // 1. 加载或新建实体
        var order = Optional.ofNullable(dto.getId()).map(materialExportOrderRepository::require).orElseGet(MaterialExportOrder::new);
        if (order.isNew()) {
            // 2a. 新建时生成编号、设置卖方
            AssertionUtils.must(dto.getCompanyId() != null, "卖方必填");
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
            order.setCompany(companyRepository.require(dto.getCompanyId()));
            order.setBiz(MaterialExportBiz.valueOf(dto.getBusinessMode().name()));
        } else {
            // 2b. 编辑时校验可编辑
            AssertionUtils.must(order.getStatus() == MaterialExportOrderStatus.DRAFT, "只有草稿可编辑");
        }
        // 3. 更新买方信息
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
        // 4. 更新收货方信息
        order.setConsigneeType(dto.getConsigneeType());
        if (dto.getConsigneeType() == ConsigneeType.CUSTOMER) {
            order.setConsigneeCustomer(dto.getConsigneeCustomerId() != null ? customerRepository.require(dto.getConsigneeCustomerId()) : null);
            order.setConsigneeFactory(null);
        } else if (dto.getConsigneeType() == ConsigneeType.FACTORY) {
            order.setConsigneeFactory(dto.getConsigneeFactoryId() != null ? factoryRepository.require(dto.getConsigneeFactoryId()) : null);
            order.setConsigneeCustomer(null);
        }
        // 5. 更新最终客户、商务条款
        order.setFinalCustomer(dto.getFinalCustomerId() != null ? customerRepository.require(dto.getFinalCustomerId()) : null);
        order.setInvoiceNo(dto.getInvoiceNo());
        order.setLoadingNo(dto.getLoadingNo());
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setIncoterms(dto.getIncoterms());
        order.setTransportType(dto.getTransportType());
        order.setShipmentDate(dto.getShipmentDate());
        order.setRemark(dto.getRemark());
        // 6. 校验必填字段
        order.validateBuyer();
        order.validateConsignee();
        order.validateFinalCustomer();
        // 7. 同步订舱进展
        order.updateBookingProgress();
        return materialExportOrderConverter.toDto(materialExportOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        // 1. 校验可删除
        var order = materialExportOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "已完成或已关联订舱单不可删除");
        // 2. 级联删除装箱明细
        var packings = materialPackingRepository.findByMaterialExportOrderId(id);
        if (!packings.isEmpty()) materialPackingRepository.deleteAll(packings);
        // 3. 级联删除物料出货
        var shipments = materialExportRepository.findByMaterialExportOrderId(id);
        if (!shipments.isEmpty()) materialExportRepository.deleteAll(shipments);
        // 4. 删除出口单
        materialExportOrderRepository.delete(order);
    }

    // 规则：DRAFT → COMPLETED，业务完成出货
    @Transactional(rollbackFor = Exception.class)
    public MaterialExportOrderDto complete(Long id) {
        var order = materialExportOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialExportOrderStatus.DRAFT, "仅草稿可完成");
        order.complete();
        return materialExportOrderConverter.toDto(materialExportOrderRepository.save(order));
    }

    // 规则：COMPLETED 后申请报关，创建出口委托
    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto applyForCustoms(Long id) {
        // 1. 校验可申请报关
        var order = materialExportOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialExportOrderStatus.DRAFT, "仅草稿可申请报关");
        var existing = exportOrderRepository.findByMaterialExportOrderId(id);
        AssertionUtils.must(existing.isEmpty(), "该出口单已存在出口委托");

        // 2. 创建出口委托
        var exportOrder = new ExportOrder();
        exportOrder.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
        exportOrder.setGoodType(GoodType.MATERIAL);
        exportOrder.setStatus(ExportOrderStatus.PENDING);
        exportOrder.setMaterialExportOrder(order);
        exportOrder.setSeller(order.getCompany());
        exportOrder.setBusinessMode(order.getBiz().toBusinessMode());
        exportOrder.setBuyerType(order.getBuyerType());
        exportOrder.setBuyerCustomer(order.getBuyerCustomer());
        exportOrder.setBuyerCompany(order.getBuyerCompany());
        exportOrder.setBuyerFactory(order.getBuyerFactory());
        exportOrder.setFinalCustomer(order.getFinalCustomer());
        exportOrder.setIncoterms(order.getIncoterms() != null ? order.getIncoterms().name() : null);
        exportOrder.setRemark(order.getRemark());
        exportOrder.determineBusinessMode();
        var saved = exportOrderRepository.save(exportOrder);

        // 3. 关联物料出货到出口委托
        var materialExports = materialExportRepository.findByMaterialExportOrderId(id);
        for (var me : materialExports) {
            me.setExportOrderId(saved.getId());
        }
        materialExportRepository.saveAll(materialExports);

        // 4. 更新出口进展
        order.updateExportProgress(ExportProgress.PROCESSING);
        materialExportOrderRepository.save(order);

        return exportOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialExportOrderDto revoke(Long id) {
        var order = materialExportOrderRepository.require(id);
        order.revoke();
        return materialExportOrderConverter.toDto(materialExportOrderRepository.save(order));
    }

    // 规则：只有草稿可添加物料出货
    @Transactional(rollbackFor = Exception.class)
    public List<MaterialExportDto> addMaterialsFromContract(AddMaterialFromContractCommand command) {
        var order = materialExportOrderRepository.require(command.getBulkShipmentOrderId());
        AssertionUtils.must(order.getStatus() == MaterialExportOrderStatus.DRAFT, "只有草稿可添加物料");
        // 规则：已提交报关的物料出口单不可添加物料出货
        AssertionUtils.must(order.canEditMaterialExports(), "已提交报关，不可添加物料出货");

        final Long bookingIdToInherit = order.getBooking() != null ? order.getBooking().getId() : null;
        final Long exportOrderIdToInherit = findRejectedExportOrderId(order.getId());

        return CollectionUtil.emptyIfNull(command.getItems()).stream().map(item -> {
            var schedule = purchaseScheduleRepository.require(item.getPurchaseScheduleId());
            var purchaseOrder = schedule.getPurchaseOrder();
            AssertionUtils.must(purchaseOrder != null && purchaseOrder.getStatus() == PurchaseOrderStatus.EFFECTIVE, "合同未生效");
            var materialRequest = schedule.getRequest();

            var shipment = new MaterialExport();
            shipment.setMaterialExportOrderId(order.getId());
            shipment.setBookingId(bookingIdToInherit);
            shipment.setExportOrderId(exportOrderIdToInherit);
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
            shipment.setExportType(MaterialExportType.GENERAL_TRADE);
            return materialExportConverter.toDto(materialExportRepository.save(shipment));
        }).toList();
    }

    // 规则：只有草稿可添加复出口物料
    // 公式：可复出口数量 = 进口数量 - 已复出口数量
    @Transactional(rollbackFor = Exception.class)
    public List<MaterialExportDto> addMaterialsFromImport(AddMaterialFromImportCommand command) {
        var order = materialExportOrderRepository.require(command.getBulkShipmentOrderId());
        AssertionUtils.must(order.getStatus() == MaterialExportOrderStatus.DRAFT, "只有草稿可添加物料");
        // 规则：已提交报关的物料出口单不可添加复出口物料
        AssertionUtils.must(order.canEditMaterialExports(), "已提交报关，不可添加复出口物料");

        final Long bookingIdToInherit = order.getBooking() != null ? order.getBooking().getId() : null;
        final Long exportOrderIdToInherit = findRejectedExportOrderId(order.getId());

        return CollectionUtil.emptyIfNull(command.getItems()).stream().map(item -> {
            var materialImport = materialImportRepository.require(item.getMaterialImportId());
            var reExportedQty = materialImportRepository.sumReExportedQtyByMaterialImportId(materialImport.getId());
            var availableQty = materialImport.getImportQty().subtract(reExportedQty);
            AssertionUtils.must(availableQty.compareTo(item.getExportQuantity()) >= 0, "可复出口数量不足，可复出口: " + availableQty + ", 需求: " + item.getExportQuantity());

            var shipment = new MaterialExport();
            shipment.setMaterialExportOrderId(order.getId());
            shipment.setBookingId(bookingIdToInherit);
            shipment.setExportOrderId(exportOrderIdToInherit);
            shipment.setMaterialImport(materialImport);
            shipment.setMaterial(materialImport.getMaterial());
            shipment.setSupplier(materialImport.getSupplier());
            shipment.setReceiveFactory(materialImport.getReceiveFactory());
            shipment.setCompany(materialImport.getCompany());
            shipment.setCustomer(materialImport.getCustomer());
            shipment.setStyle(materialImport.getStyle());
            shipment.setBulkOrder(materialImport.getBulkOrder());
            shipment.setExportQuantity(item.getExportQuantity());
            shipment.setTotalGrossWeight(item.getTotalGrossWeight());
            shipment.setTotalNetWeight(item.getTotalNetWeight());
            shipment.setTotalVolume(item.getTotalVolume());
            shipment.setTotalPackages(item.getTotalPackages());
            shipment.setPackagingMethod(item.getPackagingMethod());
            shipment.setContractUnitPrice(materialImport.getContractUnitPrice());
            shipment.setPurchaseCurrency(materialImport.getPurchaseCurrency());
            shipment.setExportType(MaterialExportType.RE_EXPORT);
            shipment.setPurchaseOrder(materialImport.getPurchaseOrder());
            if (materialImport.getPurchaseSchedule() != null) {
                shipment.setPurchaseScheduleId(materialImport.getPurchaseSchedule().getId());
            }
            return materialExportConverter.toDto(materialExportRepository.save(shipment));
        }).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeMaterial(Long materialExportId) {
        var shipment = materialExportRepository.require(materialExportId);
        // 规则：已报关的物料出口不可移除（退单后恢复）
        AssertionUtils.must(shipment.getExportOrderId() == null || isExportOrderRejected(shipment.getExportOrderId()), "已报关的物料出货不能移除");
        var batch = shipment.getMaterialBatch();
        if (batch != null) materialBatchRepository.delete(batch);
        materialExportRepository.delete(shipment);
    }

    @Transactional(readOnly = true)
    public List<MaterialExportDto> listMaterials(Long orderId) {
        return materialExportRepository.findByMaterialExportOrderId(orderId).stream().map(materialExportConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialExportDto updateMaterialExports(UpdateMaterialExportCommand command) {
        var shipment = materialExportRepository.require(command.getId());
        // 规则：已提交报关的物料出货不可编辑（退单后恢复）
        AssertionUtils.must(shipment.getExportOrderId() == null || isExportOrderRejected(shipment.getExportOrderId()), "已报关的物料出货不可编辑");
        if (command.getItemNo() != null) shipment.setItemNo(command.getItemNo());
        if (command.getExportQuantity() != null) shipment.setExportQuantity(command.getExportQuantity());
        if (command.getTotalGrossWeight() != null) shipment.setTotalGrossWeight(command.getTotalGrossWeight());
        if (command.getTotalNetWeight() != null) shipment.setTotalNetWeight(command.getTotalNetWeight());
        if (command.getTotalVolume() != null) shipment.setTotalVolume(command.getTotalVolume());
        if (command.getTotalPackages() != null) shipment.setTotalPackages(command.getTotalPackages());
        if (command.getPackagingMethod() != null) shipment.setPackagingMethod(command.getPackagingMethod());
        if (command.getBrand() != null) shipment.setBrand(command.getBrand());
        if (command.getInlandOrigin() != null) shipment.setInlandOrigin(command.getInlandOrigin());
        if (command.getHsCode() != null) shipment.setHsCode(command.getHsCode());
        if (command.getIsSupplierSelfDeclaration() != null) shipment.setIsSupplierSelfDeclaration(command.getIsSupplierSelfDeclaration());
        return materialExportConverter.toDto(materialExportRepository.save(shipment));
    }

    // 规则：关务给物料分配手册项号
    @Transactional(rollbackFor = Exception.class)
    public MaterialExportDto updateMaterialCustoms(Long materialExportId, Long emlHeadId, Integer emlItemNo) {
        var shipment = materialExportRepository.require(materialExportId);
        if (emlHeadId != null) {
            shipment.setEmlHead(sasNptsEmlHeadRepository.getReferenceById(emlHeadId));
        }
        if (emlItemNo != null) shipment.setEmlItemNo(emlItemNo);
        return materialExportConverter.toDto(materialExportRepository.save(shipment));
    }

    @Transactional(readOnly = true)
    public List<AvailableImportDto> listAvailableImports() {
        var rows = materialImportRepository.findAvailableForReExport();
        var list = new java.util.ArrayList<AvailableImportDto>();
        for (Object[] row : rows) {
            var miId = (Long) row[0];
            var importOrderNo = row[1] != null ? row[1].toString() : null;
            var materialCode = (String) row[2];
            var materialName = (String) row[3];
            var supplierShortName = (String) row[4];
            var importQty = (BigDecimal) row[5];
            var reExportedQty = (BigDecimal) row[6];
            list.add(new AvailableImportDto().setMaterialImportId(miId).setImportOrderNo(importOrderNo).setMaterialCode(materialCode).setMaterialName(materialName).setSupplierShortName(supplierShortName).setImportQty(importQty).setReExportedQty(reExportedQty).setAvailableQty(importQty.subtract(reExportedQty)));
        }
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialPackingDto> saveGoods(Long orderId, List<MaterialPackingDto> goods) {
        var order = materialExportOrderRepository.require(orderId);
        AssertionUtils.must(order.canEditGoods(), "只有草稿可编辑装箱明细");
        return CollectionUtil.emptyIfNull(goods).stream().map(dto -> {
            var good = Optional.ofNullable(dto.getId()).map(materialPackingRepository::require).orElseGet(MaterialPacking::new);
            good.setMaterialExportOrder(order);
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
            return toPackingDto(materialPackingRepository.save(good));
        }).toList();
    }

    // 规则：从物料出口单创建订舱委托
    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto createBooking(Long orderId, CreateBookingFromBulkShipmentOrderCommand command) {
        // 1. 校验前置条件
        var order = materialExportOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == MaterialExportOrderStatus.DRAFT, "只有草稿可创建订舱");
        AssertionUtils.must(order.getBooking() == null, "已关联订舱单");

        // 2. 创建订舱单
        var booking = new ShipmentBooking();
        booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_BOOKING));
        booking.setCompany(order.getCompany());
        booking.setBusinessMode(order.getBiz().toBusinessMode());
        booking.setGoodType(GoodType.MATERIAL);
        booking.setStatus(ShipmentBookingStatus.PENDING);
        booking.setBookingInstruction(command.getBookingInstruction());
        booking.setContainerType(command.getContainerType());
        booking.setContainerQuantity(command.getContainerQuantity());
        booking.setContainerMode(command.getContainerMode());
        booking.setTransportType(order.getTransportType());
        booking.setPaymentMethod(order.getPaymentMethod());
        booking.setIncoterms(order.getIncoterms());
        booking.setPortOfLoading(command.getPortOfLoading());
        booking.setPortOfDestination(command.getPortOfDestination());
        booking.setConsigneeType(order.getConsigneeType());
        if (order.getConsigneeType() == ConsigneeType.CUSTOMER) {
            booking.setConsigneeCustomer(order.getConsigneeCustomer());
        } else if (order.getConsigneeType() == ConsigneeType.FACTORY) {
            booking.setConsigneeFactory(order.getConsigneeFactory());
        }
        booking.setFinalCustomer(order.getFinalCustomer());
        booking.setConsignee(command.getConsignee());
        booking.setConsigneeEn(command.getConsigneeEn());
        booking.setConsigneeAddress(command.getConsigneeAddress());
        booking.setNotifier(command.getNotifier());

        var savedBooking = shipmentBookingRepository.save(booking);

        // 3. 关联出口单到订舱
        order.setBooking(savedBooking);
        order.updateBookingProgress();
        materialExportOrderRepository.save(order);

        // 4. 关联装箱明细到订舱
        var packings = materialPackingRepository.findByMaterialExportOrderId(orderId);
        packings.forEach(packing -> {
            packing.setShipmentBooking(savedBooking);
            materialPackingRepository.save(packing);
        });

        return shipmentBookingConverter.toDto(savedBooking);
    }

    // 规则：仅已完成的生产用料出口可生成收料单
    @Transactional(rollbackFor = Exception.class)
    public List<MaterialReceiptDto> generateReceipts(Long orderId) {
        var order = materialExportOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == MaterialExportOrderStatus.COMPLETED, "仅已完成可生成收料单");

        var shipments = materialExportRepository.findByMaterialExportOrderId(orderId);
        AssertionUtils.must(!shipments.isEmpty(), "没有物料出货明细，无法生成收料单");

        var groupedByContract = shipments.stream().filter(s -> s.getPurchaseOrder() != null).collect(java.util.stream.Collectors.groupingBy(MaterialExport::getPurchaseOrder));
        var receipts = new java.util.ArrayList<MaterialReceipt>();
        for (var entry : groupedByContract.entrySet()) {
            var purchaseOrder = entry.getKey();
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
            receipt.setBulkShipmentOrderId(orderId);
            for (var shipment : entry.getValue()) {
                var schedule = purchaseScheduleRepository.require(shipment.getPurchaseScheduleId());
                var materialRequest = schedule.getRequest();
                var batch = new MaterialBatch();
                batch.setMaterialExport(shipment);
                batch.setMaterialReceipt(receipt);
                batch.setPurchaseSchedule(schedule);
                batch.setPurchaseOrderEntry(schedule.getPurchaseOrderEntry());
                batch.setMaterialRequest(materialRequest);
                if (materialRequest != null) { batch.setVasBom(materialRequest.getVasBom()); batch.setBulkBom(materialRequest.getBulkBom()); batch.setBulkMaterial(materialRequest.getBulkMaterial()); }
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
                batch.setPurchaseTaxRate(receipt.getPurchaseOrder().getTaxRate());
                batch.setStatus(MaterialBatchStatus.PENDING);
                receipt.getItems().add(batch);
                shipment.setMaterialBatch(batch);
            }
            materialReceiptRepository.save(receipt);
            receipts.add(receipt);
        }
        materialExportRepository.saveAll(shipments);
        return receipts.stream().map(materialReceiptConverter::toDto).toList();
    }

    private MaterialPackingDto toPackingDto(MaterialPacking packing) {
        if (packing == null) return null;
        var dto = new MaterialPackingDto();
        dto.setId(packing.getId()); dto.setVersion(packing.getVersion());
        dto.setPackingUnit(packing.getPackingUnit());
        dto.setEstimatedQty(packing.getEstimatedQty()); dto.setEstimatedWeight(packing.getEstimatedWeight()); dto.setEstimatedVolume(packing.getEstimatedVolume());
        dto.setActualQty(packing.getActualQty()); dto.setActualWeight(packing.getActualWeight()); dto.setActualVolume(packing.getActualVolume());
        dto.setIsStocked(packing.getIsStocked()); dto.setResponsiblePerson(packing.getResponsiblePerson());
        dto.setSupplierId(packing.getSupplier() != null ? packing.getSupplier().getId() : null);
        dto.setEstimatedArrivalDate(packing.getEstimatedArrivalDate());
        dto.setIsWarehouseFeeOnSite(packing.getIsWarehouseFeeOnSite()); dto.setLatestDeliveryDate(packing.getLatestDeliveryDate());
        dto.setWarehouseNo(packing.getWarehouseNo());
        return dto;
    }

    private boolean isExportOrderRejected(Long exportOrderId) {
        return exportOrderRepository.findById(exportOrderId)
            .map(e -> e.getStatus().isRejected())
            .orElse(false);
    }

    private Long findRejectedExportOrderId(Long materialExportOrderId) {
        var exportOrders = exportOrderRepository.findByMaterialExportOrderId(materialExportOrderId);
        if (exportOrders.size() == 1 && exportOrders.get(0).getStatus().isRejected()) {
            return exportOrders.get(0).getId();
        }
        return null;
    }
}
