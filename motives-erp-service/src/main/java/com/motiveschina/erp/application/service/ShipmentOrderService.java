package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderGoodDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.shipment.exp.MaterialExportRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderGood;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderGoodRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final MaterialExportRepository materialExportRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final ShipmentOrderConverter shipmentOrderConverter;

    @Transactional(readOnly = true)
    public Page<ShipmentOrderDto> query(ShipmentOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(ShipmentOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getLoadingNo()), (root, q, b) -> b.like(root.get(ShipmentOrder.Fields.loadingNo), "%" + query.getLoadingNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.goodType), query.getGoodType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ShipmentOrder.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getDeliveryDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(ShipmentOrder.Fields.deliveryDate), query.getDeliveryDateFrom()))
            .and(Objects.nonNull(query.getDeliveryDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(ShipmentOrder.Fields.deliveryDate), query.getDeliveryDateTo()))
            .getSpec();
        var page = shipmentOrderRepository.findAll(spec, pageable);
        return page.map(shipmentOrderConverter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public ShipmentOrderDto getById(Long id) {
        var order = shipmentOrderRepository.require(id);
        return shipmentOrderConverter.toDto(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto save(ShipmentOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(shipmentOrderRepository::require)
            .orElseGet(ShipmentOrder::new);

        if (order.isNew()) {
            // 规则：新建时必填字段校验
            AssertionUtils.must(dto.getCustomerId() != null, "客户必填");
            AssertionUtils.must(dto.getGoodType() != null, "货物类型必填");
            order.setCustomer(customerRepository.require(dto.getCustomerId()));
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER));
            order.setGoodType(dto.getGoodType());
            order.setStatus(ShipmentOrderStatus.DRAFT);
            // 规则：物料类型创建时生成发票号
            if (order.getGoodType() == GoodType.MATERIAL) {
                order.setInvoiceNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER).toString());
            }
        } else {
            // 规则：仅草稿可修改
            AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可修改");
        }

        order.setLoadingNo(dto.getLoadingNo());
        order.setReceiveFactory(dto.getReceiveFactoryId() != null ? factoryRepository.require(dto.getReceiveFactoryId()) : null);
        order.setDeliveryDate(dto.getDeliveryDate());
        order.setPortOfLoading(dto.getPortOfLoading());
        order.setPortOfDestination(dto.getPortOfDestination());
        order.setShipper(dto.getShipper());
        order.setConsignee(dto.getConsignee());
        order.setConsigneeAddress(dto.getConsigneeAddress());
        order.setNotifier(dto.getNotifier());
        order.setLoadingContact(dto.getLoadingContact());
        order.setRemark(dto.getRemark());

        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto submit(Long id) {
        var order = shipmentOrderRepository.require(id);
        // 规则：仅草稿可提交
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可提交");
        // 规则：物料类型提交时生成发票号
        String invoiceNo = null;
        if (order.getGoodType() == GoodType.MATERIAL && StringUtils.isBlank(order.getInvoiceNo())) {
            invoiceNo = ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_ORDER).toString();
        }
        order.submit(invoiceNo);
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
    public ShipmentOrderDto revoke(Long id) {
        var order = shipmentOrderRepository.require(id);
        // 规则：仅生效可撤销
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.EFFECTIVE, "仅生效可撤销");
        order.revoke();
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ShipmentOrderGoodDto> saveGoods(Long orderId, List<ShipmentOrderGoodDto> goods) {
        var order = shipmentOrderRepository.require(orderId);
        // 规则：仅草稿可编辑商品明细
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "仅草稿可编辑商品明细");

        var savedGoods = CollectionUtil.emptyIfNull(goods).stream()
            .map(dto -> {
                var good = Optional.ofNullable(dto.getId())
                    .map(shipmentOrderGoodRepository::require)
                    .orElseGet(ShipmentOrderGood::new);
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
                return shipmentOrderGoodRepository.save(good);
            })
            .toList();
        return savedGoods.stream().map(shipmentOrderConverter::toGoodDto).toList();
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
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto markBooked(Long id) {
        var order = shipmentOrderRepository.require(id);
        // 规则：只有生效状态可以标记订舱
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.EFFECTIVE, "仅生效可标记订舱");
        // 规则：只有待订舱状态可以标记
        AssertionUtils.must(order.getShipmentProgress() == ShipmentProgress.PENDING, "仅待订舱可标记");
        order.setShipmentProgress(ShipmentProgress.ONGOING);
        var saved = shipmentOrderRepository.save(order);
        return shipmentOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrderDto markShipped(Long id) {
        var order = shipmentOrderRepository.require(id);
        // 规则：只有订舱中状态可以标记发货
        AssertionUtils.must(order.getShipmentProgress() == ShipmentProgress.ONGOING, "仅订舱中可标记发货");
        order.setShipmentProgress(ShipmentProgress.COMPLETED);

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
    public void markGoodStocked(Long goodId, Boolean isStocked) {
        var good = shipmentOrderGoodRepository.require(goodId);
        good.setIsStocked(isStocked);
        shipmentOrderGoodRepository.save(good);
    }
}
