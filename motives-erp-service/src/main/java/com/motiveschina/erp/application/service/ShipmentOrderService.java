package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.ExportOrderConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.model.command.CreateExportOrderFromShipmentOrderCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentStatus;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderStatus;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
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

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShipmentOrderService {

    private final ShipmentOrderRepository shipmentOrderRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final ExportOrderConverter exportOrderConverter;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ProductionManager productionManager;

    @Transactional(readOnly = true)
    public Page<ShipmentOrderDto> query(ShipmentOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(ShipmentOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getLoadingNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.loadingNo), "%" + query.getLoadingNo() + "%"))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.company).get("id"), query.getCompanyId()))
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
        return shipmentOrderConverter.toDto(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto save(ShipmentOrderDto dto) {
        var order = Optional.ofNullable(dto.getId()).map(shipmentOrderRepository::require).orElseGet(ShipmentOrder::new);

        if (order.isNew()) {
            AssertionUtils.must(dto.getCompanyId() != null, "出货账户必填");
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
            order.setCompany(companyRepository.require(dto.getCompanyId()));
            order.setStatus(ShipmentOrderStatus.PROCESSING);
        } else {
            AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.PROCESSING, "只有出货中可编辑");
        }

        order.setOverseasBuyerCompany(dto.getOverseasBuyerCompanyId() != null ? companyRepository.require(dto.getOverseasBuyerCompanyId()) : null);
        order.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        order.setInvoiceNo(dto.getInvoiceNo());
        order.setLoadingNo(dto.getLoadingNo());
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setIncoterms(dto.getIncoterms());
        order.setTransportType(dto.getTransportType());
        order.setShipmentDate(dto.getShipmentDate());
        order.setRemark(dto.getRemark());

        order.validate();
        order.updateBookingProgress();
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "已完成或已关联出口单/订舱单不可删除");

        var bulks = bulkShipmentRepository.findByShipmentOrderId(id);
        if (!bulks.isEmpty()) bulkShipmentRepository.deleteAll(bulks);

        shipmentOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto complete(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.PROCESSING, "仅出货中可完成");
        order.complete();

        var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(id);
        bulkShipments.forEach(bulk -> {
            bulk.markShipped();
            bulkShipmentRepository.save(bulk);
        });
        productionManager.syncLogisticsStatus(order);

        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto revoke(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.COMPLETED, "只有已完成可撤销");

        var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(id);
        bulkShipments.forEach(bulk -> {
            bulk.revokeShipment();
            bulkShipmentRepository.save(bulk);
        });
        productionManager.syncLogisticsStatus(order);

        order.revoke();
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportOrderDto createExportOrder(Long shipmentOrderId, CreateExportOrderFromShipmentOrderCommand command) {
        var shipmentOrder = shipmentOrderRepository.require(shipmentOrderId);
        AssertionUtils.must(shipmentOrder.getStatus() == ShipmentOrderStatus.PROCESSING, "只有出货中状态的出货单才能创建出口单");

        var existingExportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrderId);
        AssertionUtils.must(existingExportOrders.isEmpty(), "该出货单已存在出口单，不能重复创建");

        var exportOrder = new ExportOrder();
        exportOrder.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
        exportOrder.setGoodType(GoodType.BULK);
        exportOrder.setStatus(ExportOrderStatus.PENDING);
        exportOrder.setShipmentOrder(shipmentOrder);
        exportOrder.setSeller(shipmentOrder.getCompany());
        exportOrder.setBuyerType(shipmentOrder.getOverseasBuyerCompany() != null ? BuyerType.COMPANY : BuyerType.CUSTOMER);
        if (shipmentOrder.getOverseasBuyerCompany() != null) {
            exportOrder.setBuyerCompany(shipmentOrder.getOverseasBuyerCompany());
        } else {
            exportOrder.setBuyerCustomer(shipmentOrder.getCustomer());
        }
        exportOrder.setFinalCustomer(shipmentOrder.getCustomer());
        exportOrder.setBusinessMode(shipmentOrder.deriveBiz().toBusinessMode());
        exportOrder.setIncoterms(shipmentOrder.getIncoterms() != null ? shipmentOrder.getIncoterms().name() : null);
        exportOrder.setRemark(command.getRemark());
        var saved = exportOrderRepository.save(exportOrder);

        var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(shipmentOrderId);
        for (var bulk : bulkShipments) {
            bulk.setExportOrderId(saved.getId());
        }
        bulkShipmentRepository.saveAll(bulkShipments);

        shipmentOrder.updateExportProgress(ExportProgress.PROCESSING);
        shipmentOrderRepository.save(shipmentOrder);

        return exportOrderConverter.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long shipmentOrderId) {
        return bulkShipmentRepository.findByShipmentOrderId(shipmentOrderId).stream().map(bulkShipmentConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableBulkShipments(Long shipmentOrderId) {
        var order = shipmentOrderRepository.require(shipmentOrderId);
        AssertionUtils.must(order.getCustomer() != null, "出货单客户不能为空");
        AssertionUtils.must(order.getShipmentDate() != null, "出货单出货日期不能为空");
        var bulks = bulkShipmentRepository.findAvailableForShipmentOrder(order.getCustomer().getId(), order.getShipmentDate());
        return bulks.stream().map(bulkShipmentConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto addBulkShipments(Long shipmentOrderId, List<Long> bulkIds) {
        var order = shipmentOrderRepository.require(shipmentOrderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.PROCESSING, "只有出货中状态可添加走货计划");
        AssertionUtils.must(order.getCustomer() != null, "出货单客户不能为空");
        AssertionUtils.must(order.getShipmentDate() != null, "出货单出货日期不能为空");

        var bulks = bulkShipmentRepository.findAllById(bulkIds);
        for (var bulk : bulks) {
            AssertionUtils.must(bulk.getStatus() == BulkShipmentStatus.EFFECTIVE, "只能选择已确认状态的走货计划");
            AssertionUtils.must(bulk.getShipmentOrderId() == null, "只能选择未绑定出货单的走货计划");
            AssertionUtils.must(bulk.getCustomer().getId().equals(order.getCustomer().getId()), "走货计划客户与出货单客户不匹配");
            AssertionUtils.must(bulk.getShipDate().equals(order.getShipmentDate()), "走货计划走货日期与出货单出货日期不匹配");
            bulk.setShipmentOrderId(shipmentOrderId);
        }
        bulkShipmentRepository.saveAll(bulks);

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

        var allBulks = bulkShipmentRepository.findByShipmentOrderId(shipmentOrderId);
        order.updateInvoiceNoFromBulkShipments(allBulks);
        shipmentOrderRepository.save(order);

        return shipmentOrderConverter.toDto(order);
    }
}
