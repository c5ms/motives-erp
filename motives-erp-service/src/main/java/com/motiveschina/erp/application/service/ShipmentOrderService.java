package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderGoodDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.exp.MaterialExportRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderGood;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderGoodRepository;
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

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShipmentOrderService {

    private final ShipmentOrderRepository shipmentOrderRepository;
    private final ShipmentOrderGoodRepository shipmentOrderGoodRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final MaterialExportRepository materialExportRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final ShipmentOrderConverter shipmentOrderConverter;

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
        var goods = shipmentOrderGoodRepository.findByShipmentOrderId(id);
        dto.setGoods(goods.stream().map(shipmentOrderConverter::toGoodDto).toList());
        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto save(ShipmentOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(shipmentOrderRepository::require)
            .orElseGet(ShipmentOrder::new);

        if (order.isNew()) {
            AssertionUtils.must(dto.getCompanyId() != null, "卖方必填");
            AssertionUtils.must(dto.getBuyerType() != null, "买方类型必填");
            AssertionUtils.must(dto.getConsigneeType() != null, "收货方类型必填");
            AssertionUtils.must(dto.getGoodType() != null, "货物类型必填");
            AssertionUtils.must(StringUtils.isNotBlank(dto.getInvoiceNo()), "走货发票号必填");
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
            order.setCompany(companyRepository.require(dto.getCompanyId()));
            order.setBuyerType(dto.getBuyerType());
            order.setConsigneeType(dto.getConsigneeType());
            order.setGoodType(dto.getGoodType());
            order.setInvoiceNo(dto.getInvoiceNo());
            order.setStatus(ShipmentOrderStatus.DRAFT);
        } else {
            AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可编辑");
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
            order.setLoadingNo(dto.getLoadingNo());
            order.setPaymentMethod(dto.getPaymentMethod());
            order.setIncoterms(dto.getIncoterms());
            order.setRemark(dto.getRemark());
        }

        order.validateBuyer();
        order.validateConsignee();
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可删除");
        shipmentOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ShipmentOrderGoodDto> saveGoods(Long orderId, List<ShipmentOrderGoodDto> goods) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可编辑商品明细");

        var savedGoods = CollectionUtil.emptyIfNull(goods).stream()
            .map(dto -> {
                var good = Optional.ofNullable(dto.getId())
                    .map(shipmentOrderGoodRepository::require)
                    .orElseGet(ShipmentOrderGood::new);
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
                return shipmentOrderGoodRepository.save(good);
            })
            .toList();
        return savedGoods.stream().map(shipmentOrderConverter::toGoodDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteGoods(Long orderId, List<Long> goodIds) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可删除商品明细");
        CollectionUtil.emptyIfNull(goodIds).forEach(goodId -> {
            var good = shipmentOrderGoodRepository.require(goodId);
            AssertionUtils.must(good.getShipmentOrder().getId().equals(orderId), "商品明细不属于当前出货单");
            shipmentOrderGoodRepository.delete(good);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto effect(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可生效");
        var goods = shipmentOrderGoodRepository.findByShipmentOrderId(id);
        AssertionUtils.must(!goods.isEmpty(), "请添加货物明细");
        order.effect();
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto ship(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.EFFECTIVE, "仅生效状态可出运");
        order.ship();

        var exportOrders = exportOrderRepository.findByShipmentOrderId(id);
        for (var exportOrder : exportOrders) {
            var materialShipments = materialExportRepository.findByExportOrderId(exportOrder.getId());
            for (var shipment : materialShipments) {
                var batch = shipment.getMaterialBatch();
                if (batch != null) {
                    batch.setShipmentProgress(ShipmentProgress.COMPLETED);
                }
            }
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

        if (currentStatus == ShipmentOrderStatus.SHIPPED) {
            order.setStatus(ShipmentOrderStatus.EFFECTIVE);
            var exportOrders = exportOrderRepository.findByShipmentOrderId(id);
            for (var exportOrder : exportOrders) {
                var materialShipments = materialExportRepository.findByExportOrderId(exportOrder.getId());
                for (var shipment : materialShipments) {
                    var batch = shipment.getMaterialBatch();
                    if (batch != null) {
                        batch.setShipmentProgress(ShipmentProgress.ONGOING);
                    }
                }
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
        var good = shipmentOrderGoodRepository.require(goodId);
        good.setIsStocked(isStocked);
        shipmentOrderGoodRepository.save(good);
    }
}
