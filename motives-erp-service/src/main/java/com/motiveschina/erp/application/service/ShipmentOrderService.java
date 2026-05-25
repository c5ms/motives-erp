package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.ShipmentFeeConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderGoodDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.shipment.exp.MaterialExportRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFee;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderGood;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderGoodRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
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
    private final ShipmentOrderGoodRepository shipmentOrderGoodRepository;
    private final ShipmentFeeRepository shipmentFeeRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final CompanyRepository companyRepository;
    private final ForwarderRepository forwarderRepository;
    private final SupplierRepository supplierRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final MaterialExportRepository materialExportRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final ShipmentFeeConverter shipmentFeeConverter;

    @Transactional(readOnly = true)
    public Page<ShipmentOrderDto> query(ShipmentOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(ShipmentOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getLoadingNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.loadingNo), "%" + query.getLoadingNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.goodType), query.getGoodType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.status), query.getStatus()))
            .and(CollectionUtil.isNotEmpty(query.getStatuses()), (root, q, b) -> root.get(ShipmentOrder.Fields.status).in(query.getStatuses()))
            .and(Objects.nonNull(query.getDeliveryDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(ShipmentOrder.Fields.deliveryDate), query.getDeliveryDateFrom()))
            .and(Objects.nonNull(query.getDeliveryDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(ShipmentOrder.Fields.deliveryDate), query.getDeliveryDateTo()))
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
        // 加载货物明细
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
            // 1. 必填字段校验
            AssertionUtils.must(dto.getCustomerId() != null, "客户必填");
            AssertionUtils.must(dto.getGoodType() != null, "货物类型必填");
            AssertionUtils.must(StringUtils.isNotBlank(dto.getInvoiceNo()), "走货发票号必填");
            AssertionUtils.must(dto.getDeliveryDate() != null, "走货船期必填");
            AssertionUtils.must(dto.getReceiveFactoryId() != null, "收料工厂必填");
            // 2. 生成单号
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
            // 3. 设置客户、货物类型、收料工厂（创建后不可修改）
            order.setCustomer(customerRepository.require(dto.getCustomerId()));
            order.setGoodType(dto.getGoodType());
            order.setReceiveFactory(factoryRepository.require(dto.getReceiveFactoryId()));
            order.setInvoiceNo(dto.getInvoiceNo());
            order.setStatus(ShipmentOrderStatus.DRAFT);
        } else {
            // 规则：仅草稿、待订舱、已订舱可编辑基本信息
            AssertionUtils.must(
                order.getStatus() == ShipmentOrderStatus.DRAFT
                    || order.getStatus() == ShipmentOrderStatus.BOOKING
                    || order.getStatus() == ShipmentOrderStatus.BOOKED,
                "仅草稿、待订舱、已订舱可编辑基本信息"
            );
        }

        // DRAFT状态可编辑全部字段
        if (order.getStatus() == ShipmentOrderStatus.DRAFT) {
            order.setDeliveryDate(dto.getDeliveryDate());
            order.setPortOfDestination(dto.getPortOfDestination());
            order.setProductName(dto.getProductName());
            order.setProductNameEn(dto.getProductNameEn());
            order.setConsignee(dto.getConsignee());
            order.setConsigneeEn(dto.getConsigneeEn());
            order.setConsigneeAddress(dto.getConsigneeAddress());
            order.setNotifier(dto.getNotifier());
            order.setLoadingContact(dto.getLoadingContact());
            order.setPaymentMethod(dto.getPaymentMethod());
            order.setIncoterms(dto.getIncoterms());
            order.setTransportType(dto.getTransportType());
            order.setWarehouseDate(dto.getWarehouseDate());
            order.setPackingDate(dto.getPackingDate());
            order.setContainerType(dto.getContainerType());
            order.setContainerQuantity(dto.getContainerQuantity());
            order.setLoadingNo(dto.getLoadingNo());
            order.setPortOfLoading(dto.getPortOfLoading());
            order.setFeeAllocationMethod(dto.getFeeAllocationMethod());
            order.setRemark(dto.getRemark());
        }
        // BOOKING/BOOKED状态可编辑进仓相关信息
        if (order.getStatus() == ShipmentOrderStatus.BOOKING || order.getStatus() == ShipmentOrderStatus.BOOKED) {
            order.setLoadingNo(dto.getLoadingNo());
            order.setPortOfLoading(dto.getPortOfLoading());
            order.setFeeAllocationMethod(dto.getFeeAllocationMethod());
            order.setWarehouseDate(dto.getWarehouseDate());
            order.setPackingDate(dto.getPackingDate());
        }

        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = shipmentOrderRepository.require(id);
        // 规则：仅草稿可删除
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可删除");
        shipmentOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ShipmentOrderGoodDto> saveGoods(Long orderId, List<ShipmentOrderGoodDto> goods) {
        var order = shipmentOrderRepository.require(orderId);
        // 规则：仅草稿、待订舱、已订舱可编辑商品明细
        AssertionUtils.must(
            order.getStatus() == ShipmentOrderStatus.DRAFT
                || order.getStatus() == ShipmentOrderStatus.BOOKING
                || order.getStatus() == ShipmentOrderStatus.BOOKED,
            "仅草稿、待订舱、已订舱可编辑商品明细"
        );

        var savedGoods = CollectionUtil.emptyIfNull(goods).stream()
            .map(dto -> {
                var good = Optional.ofNullable(dto.getId())
                    .map(shipmentOrderGoodRepository::require)
                    .orElseGet(ShipmentOrderGood::new);
                // 规则：新增货物明细只能在草稿状态
                if (good.isNew() && order.getStatus() != ShipmentOrderStatus.DRAFT) {
                    AssertionUtils.must(false, "非草稿状态不能新增货物明细");
                }
                good.setShipmentOrder(order);
                good.setGoodType(dto.getGoodType() != null ? dto.getGoodType() : order.getGoodType());
                good.setPackingUnit(dto.getPackingUnit());
                // 规则：预计数量仅在草稿可编辑
                if (order.getStatus() == ShipmentOrderStatus.DRAFT) {
                    good.setEstimatedQty(dto.getEstimatedQty());
                    good.setEstimatedWeight(dto.getEstimatedWeight());
                    good.setEstimatedVolume(dto.getEstimatedVolume());
                    good.setResponsiblePerson(dto.getResponsiblePerson());
                    good.setSupplier(dto.getSupplierId() != null ? supplierRepository.require(dto.getSupplierId()) : null);
                    good.setEstimatedArrivalDate(dto.getEstimatedArrivalDate());
                    good.setIsWarehouseFeeOnSite(dto.getIsWarehouseFeeOnSite() != null ? dto.getIsWarehouseFeeOnSite() : false);
                    good.setLatestDeliveryDate(dto.getLatestDeliveryDate());
                }
                // 规则：实际数量和已到仓标记在待订舱和已订舱可编辑
                if (order.getStatus() == ShipmentOrderStatus.BOOKING || order.getStatus() == ShipmentOrderStatus.BOOKED) {
                    good.setActualQty(dto.getActualQty());
                    good.setActualWeight(dto.getActualWeight());
                    good.setActualVolume(dto.getActualVolume());
                    good.setIsStocked(dto.getIsStocked() != null ? dto.getIsStocked() : false);
                } else {
                    // DRAFT状态也可以设置已到仓标记
                    good.setIsStocked(dto.getIsStocked() != null ? dto.getIsStocked() : false);
                }
                return shipmentOrderGoodRepository.save(good);
            })
            .toList();
        // 更新主表汇总
        updateGoodsSummary(orderId);
        return savedGoods.stream().map(shipmentOrderConverter::toGoodDto).toList();
    }

    private void updateGoodsSummary(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        var goods = shipmentOrderGoodRepository.findByShipmentOrderId(orderId);
        order.setTotalEstimatedQty(goods.stream()
            .map(ShipmentOrderGood::getEstimatedQty)
            .filter(Objects::nonNull)
            .reduce(0, Integer::sum));
        order.setTotalEstimatedWeight(goods.stream()
            .map(ShipmentOrderGood::getEstimatedWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        order.setTotalEstimatedVolume(goods.stream()
            .map(ShipmentOrderGood::getEstimatedVolume)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        order.setTotalActualQty(goods.stream()
            .map(ShipmentOrderGood::getActualQty)
            .filter(Objects::nonNull)
            .reduce(0, Integer::sum));
        order.setTotalActualWeight(goods.stream()
            .map(ShipmentOrderGood::getActualWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        order.setTotalActualVolume(goods.stream()
            .map(ShipmentOrderGood::getActualVolume)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        shipmentOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteGoods(Long orderId, List<Long> goodIds) {
        var order = shipmentOrderRepository.require(orderId);
        // 规则：仅草稿可删除商品明细
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可删除商品明细");
        CollectionUtil.emptyIfNull(goodIds).forEach(goodId -> {
            var good = shipmentOrderGoodRepository.require(goodId);
            // 规则：只能删除属于当前出货单的商品明细
            AssertionUtils.must(good.getShipmentOrder().getId().equals(orderId), "商品明细不属于当前出货单");
            shipmentOrderGoodRepository.delete(good);
        });
        // 更新主表汇总
        updateGoodsSummary(orderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto submit(Long id) {
        var order = shipmentOrderRepository.require(id);
        // 规则：仅草稿可提交
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可提交");
        // 规则：提交时必须有货物明细
        var goods = shipmentOrderGoodRepository.findByShipmentOrderId(id);
        AssertionUtils.must(!goods.isEmpty(), "请添加货物明细");
        // 规则：DRAFT → PENDING_BOOKING
        order.setStatus(ShipmentOrderStatus.BOOKING);
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto markBooked(Long id, String loadingNo) {
        var order = shipmentOrderRepository.require(id);
        // 规则：仅待订舱可标记订舱
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.BOOKING, "仅待订舱可标记订舱");
        // 规则：进舱编号必填
        AssertionUtils.must(StringUtils.isNotBlank(loadingNo), "请填写进舱编号");
        // 规则：预计数量必填
        var goods = shipmentOrderGoodRepository.findByShipmentOrderId(id);
        AssertionUtils.must(!goods.isEmpty(), "请添加商品明细");
        for (var good : goods) {
            AssertionUtils.must(good.getEstimatedQty() != null && good.getEstimatedQty() > 0, "商品明细预计数量必填");
        }
        // 保存进舱编号
        order.setLoadingNo(loadingNo);
        // 规则：PENDING_BOOKING → BOOKED
        order.setStatus(ShipmentOrderStatus.BOOKED);
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto markShipped(Long id) {
        var order = shipmentOrderRepository.require(id);
        // 规则：仅已订舱可标记发货
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.BOOKED, "仅已订舱可标记发货");
        // 规则：BOOKED → SHIPPED
        order.setStatus(ShipmentOrderStatus.SHIPPED);

        // 规则：标记发货时，更新关联出口单的物料批次状态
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
        // 规则：草稿不可撤销
        AssertionUtils.must(currentStatus != ShipmentOrderStatus.DRAFT, "草稿不可撤销");

        if (currentStatus == ShipmentOrderStatus.SHIPPED) {
            // 规则：SHIPPED → BOOKED，恢复物料批次状态
            order.setStatus(ShipmentOrderStatus.BOOKED);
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
        } else if (currentStatus == ShipmentOrderStatus.BOOKED) {
            // 规则：BOOKED → BOOKING，清除进舱编号
            order.setStatus(ShipmentOrderStatus.BOOKING);
            order.setLoadingNo(null);
        } else if (currentStatus == ShipmentOrderStatus.BOOKING) {
            // 规则：BOOKING → DRAFT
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

    @Transactional(readOnly = true)
    public List<ShipmentFeeDto> findFees(Long orderId) {
        var fees = shipmentFeeRepository.findByShipmentOrderId(orderId);
        return shipmentFeeConverter.toDtoList(fees);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ShipmentFeeDto> saveFees(Long orderId, List<ShipmentFeeDto> fees) {
        var order = shipmentOrderRepository.require(orderId);
        // 规则：仅待订舱和已订舱可编辑费用
        AssertionUtils.must(
            order.getStatus() == ShipmentOrderStatus.BOOKING
                || order.getStatus() == ShipmentOrderStatus.BOOKED,
            "仅待订舱和已订舱可编辑费用"
        );

        // 规则：校验费用数据
        for (var fee : CollectionUtil.emptyIfNull(fees)) {
            AssertionUtils.must(fee.getCompanyId() != null, "往来账户必填");
            AssertionUtils.must(fee.getExpectedAmount() != null && fee.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0, "预计金额必须大于0");
        }

        // 删除旧费用
        shipmentFeeRepository.deleteByShipmentOrderId(orderId);

        // 保存新费用
        var savedFees = CollectionUtil.emptyIfNull(fees).stream()
            .map(dto -> {
                var entity = new ShipmentFee();
                entity.setShipmentOrder(order);
                entity.setCompany(companyRepository.require(dto.getCompanyId()));
                entity.setForwarder(dto.getForwarderId() != null ? forwarderRepository.require(dto.getForwarderId()) : null);
                entity.setFeeType(dto.getFeeType());
                entity.setCurrency(dto.getCurrency());
                entity.setExpectedAmount(dto.getExpectedAmount());
                entity.setActualAmount(dto.getActualAmount());
                entity.setRemark(dto.getRemark());
                return shipmentFeeRepository.save(entity);
            })
            .toList();
        return shipmentFeeConverter.toDtoList(savedFees);
    }
}
