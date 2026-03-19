package com.motiveschina.erp.application.service;

import cn.hutool.core.util.BooleanUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.BulkShipmentQuery;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkShipmentService {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ProductionScheduleConverter productionScheduleConverter;

    /**
     * 解析排产：优先用 productionScheduleId；否则用 bulkOrderId 查该订单的排产（须合同生效）。
     */
    private ProductionSchedule resolveProductionSchedule(BulkShipmentDto dto) {
        if (dto.getProductionScheduleId() != null) {
            var schedule = productionScheduleRepository.findById(dto.getProductionScheduleId()).orElseThrow(() -> BusinessException.of("排产不存在"));
            AssertionUtils.must(schedule.getBulkOrder() != null, "排产未关联大货订单");
            AssertionUtils.must(schedule.getCustomer() != null, "排产未关联客户");
            return schedule;
        }
        if (dto.getBulkOrderId() != null) {
            var schedule = productionScheduleRepository.findByBulkOrderId(dto.getBulkOrderId())
                .orElseThrow(() -> BusinessException.of("该大货订单暂无可用排产，请先完成排产并合同生效"));
            AssertionUtils.must(schedule.getStatus() == ProductionScheduleStatus.CONTRACT_EFFECTIVE, "该大货订单排产未合同生效，请先完成排产并合同生效");
            AssertionUtils.must(schedule.getBulkOrder() != null, "排产未关联大货订单");
            AssertionUtils.must(schedule.getCustomer() != null, "排产未关联客户");
            return schedule;
        }
        throw BusinessException.of("请选择排产或大货订单");
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentDto save(BulkShipmentDto dto) {
        var shipment = Optional.ofNullable(dto.getId())
            .map(bulkShipmentRepository::require)
            .orElseGet(BulkShipment::new);

        if (shipment.isNew()) {
            var schedule = resolveProductionSchedule(dto);
            BulkOrder bulkOrder = schedule.getBulkOrder();

            shipment.setStyle(bulkOrder.getStyle());
            shipment.setCustomer(schedule.getCustomer());
            shipment.setEmlHead(schedule.getEmlHead());
            shipment.setEmlFactory(schedule.getEmlHead() != null ? schedule.getEmlHead().getFactory() : null);
            shipment.setBulkOrder(bulkOrder);
            shipment.setOutboundFactory(schedule.getFactory());
            shipment.setTakingFactory(bulkOrder.getTakingFactory());
            shipment.setProductionSchedule(schedule);
        } else {
            AssertionUtils.must(shipment.getStatus().ordinal() <= BulkShipmentStatus.ACCEPTED.ordinal(), "计划已受理，不可更改");
            // 旧数据补全：若未持久化手册工厂但有关联手册，则从手册带出并持久化
            if (shipment.getEmlFactory() == null && shipment.getEmlHead() != null) {
                shipment.setEmlFactory(shipment.getEmlHead().getFactory());
            }
        }

        shipment.setInvoiceNo(dto.getInvoiceNo());
        shipment.setShipDate(dto.getShipDate());
        shipment.setPaymentMethod(dto.getPaymentMethod());
        shipment.setTransportType(dto.getTransportType());
        shipment.setIncoterms(dto.getIncoterms());
        shipment.setBrand(dto.getBrand());
        shipment.setInlandOrigin(dto.getInlandOrigin());
        shipment.setShipQuantity(dto.getShipQuantity());
        shipment.setStockedQuantity(dto.getStockedQuantity());
        shipment.setGrossWeight(dto.getGrossWeight());
        shipment.setNetWeight(dto.getNetWeight());
        shipment.setTotalVolume(dto.getTotalVolume());
        shipment.setHangingMethod(dto.getHangingMethod());
        shipment.setCartonType(dto.getCartonType());
        shipment.setCartonQuantity(dto.getCartonQuantity());
        shipment.setPacking(dto.getPacking());
        shipment.setRemark(dto.getRemark());

        boolean wasFinal = BooleanUtil.isTrue(dto.getIsFinal());
        shipment.setIsFinal(wasFinal);
        shipment.tidy();
        bulkShipmentRepository.save(shipment);

        BulkOrder order = shipment.getBulkOrder();
        if (wasFinal) {
            AssertionUtils.must(!bulkShipmentRepository.existsFinalByBulkOrderIdExcept(order.getId(), shipment.getId()), "该大货订单已有最后一次走货");
        }

        // 找到该订单下最后一次走货，同步其船期到订单；没有则置空
        Optional<BulkShipment> finalShipment = bulkShipmentRepository.findFirstByBulkOrder_IdAndIsFinalTrue(order.getId());
        order.setLastShipmentPlanDate(finalShipment.map(BulkShipment::getShipDate).orElse(null));
        bulkOrderRepository.save(order);

        return bulkShipmentConverter.toDto(shipment);
    }

    @Transactional(readOnly = true)
    public Page<BulkShipmentDto> query(BulkShipmentQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkShipment.class)
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> b.like(root.get("invoiceNo"), "%" + query.getInvoiceNo().trim() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(Objects.nonNull(query.getProductionScheduleId()), (root, q, b) -> b.equal(root.get("productionSchedule").get("id"), query.getProductionScheduleId()))
            .and(Objects.nonNull(query.getCreateAtStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(Objects.nonNull(query.getCreateAtEnd()), (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> b.like(root.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .getSpec();
        var page = bulkShipmentRepository.findAll(spec, pageable);
        return page.map(bulkShipmentConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductionScheduleDto> listAvailableSchedules() {
        var schedules = productionScheduleRepository.findByStatus(ProductionScheduleStatus.CONTRACT_EFFECTIVE);
        return new ArrayList<>(schedules).stream().map(productionScheduleConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<BulkShipmentDto> getById(Long id) {
        return bulkShipmentRepository.findById(id).map(bulkShipmentConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        BulkShipment shipment = bulkShipmentRepository.require(id);
        AssertionUtils.must(shipment.getStatus() == BulkShipmentStatus.DRAFT, "仅计划中的走货计划可删除");
        bulkShipmentRepository.delete(shipment);
    }
}
