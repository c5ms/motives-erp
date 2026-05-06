package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleOrderConverter;
import com.motiveschina.erp.application.model.dto.SampleOrderChargeDto;
import com.motiveschina.erp.application.model.dto.SampleOrderDto;
import com.motiveschina.erp.application.model.dto.SampleOrderItemDto;
import com.motiveschina.erp.application.model.query.SampleOrderQuery;
import com.motiveschina.erp.application.manager.SampleManager;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.develop.order.*;
import com.motiveschina.erp.domain.develop.production.SampleProductionScheduleRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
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
public class SampleOrderService {

    private final com.motiveschina.erp.domain.develop.order.SampleOrderRepository sampleOrderRepository;
    private final SampleOrderItemRepository sampleOrderItemRepository;
    private final SampleProductionScheduleRepository sampleProductionScheduleRepository;
    private final SampleManager sampleManager;
    private final CustomerRepository customerRepository;
    private final StyleRepository styleRepository;
    private final SampleOrderConverter sampleOrderConverter;

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto save(SampleOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(sampleOrderRepository::require)
            .orElseGet(SampleOrder::new);

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_ORDER));
            order.setStatus(SampleOrderStatus.DRAFT);
        }

        order.setCustomer(customerRepository.require(dto.getCustomerId()));
        order.setStyle(styleRepository.require(dto.getStyleId()));
        order.setDeliveryDate(dto.getDeliveryDate());
        order.setRemark(dto.getRemark());
        order.setRoundNo(dto.getRoundNo());
        order.setRequirement(dto.getRequirement());
        order.setChargeCurrency(dto.getChargeCurrency());

        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SampleOrderItemDto> saveItems(Long orderId, List<SampleOrderItemDto> itemDtos) {
        var order = sampleOrderRepository.require(orderId);
        var saved = new ArrayList<SampleOrderItem>();
        for (var itemDto : itemDtos) {
            var item = Optional.ofNullable(itemDto.getId()).flatMap(order::findItem).orElseGet(order::createItem);
            item.setColor(itemDto.getColor());
            item.setSize(itemDto.getSize());
            item.setQuantity(itemDto.getQuantity());
            item.setDescription(itemDto.getDescription());
            saved.add(item);
            sampleOrderItemRepository.save(item);
        }
        order.tidy();
        sampleOrderRepository.save(order);
        return saved.stream().map(sampleOrderConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var order = sampleOrderRepository.require(orderId);
        order.removeItems(itemIds);
        order.tidy();
        sampleOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<SampleOrderChargeDto> saveCharges(Long orderId, List<SampleOrderChargeDto> chargeDtos) {
        var order = sampleOrderRepository.require(orderId);
        var saved = new ArrayList<SampleOrderCharge>();
        for (var chargeDto : chargeDtos) {
            var charge = Optional.ofNullable(chargeDto.getId()).flatMap(order::findCharge).orElseGet(order::createCharge);
            charge.setFeeType(chargeDto.getFeeType());
            charge.setAmount(chargeDto.getAmount());
            charge.setRemark(chargeDto.getRemark());
            saved.add(charge);
        }
        order.tidy();
        sampleOrderRepository.save(order);
        return saved.stream().map(sampleOrderConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCharges(Long orderId, List<Long> chargeIds) {
        var order = sampleOrderRepository.require(orderId);
        order.removeCharges(chargeIds);
        order.tidy();
        sampleOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = sampleOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.DRAFT, "只有草稿状态可删除");
        sampleProductionScheduleRepository.findBySampleOrderId(id).ifPresent(sampleProductionScheduleRepository::delete);
        sampleOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto submit(Long id) {
        var order = sampleOrderRepository.findByIdWithItemsAndCharges(id).orElseThrow();
        AssertionUtils.must(order.getStatus() == SampleOrderStatus.DRAFT, "只有草稿状态可提交");
        order.submit();
        sampleManager.planFor(order);
        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDto complete(Long id) {
        var order = sampleOrderRepository.findByIdWithItemsAndCharges(id).orElseThrow();
        AssertionUtils.must(order.getStatus() != SampleOrderStatus.DRAFT, "草稿状态不能完成");
        AssertionUtils.must(order.getStatus() != SampleOrderStatus.COMPLETED, "打样单已完成");
        AssertionUtils.must(order.getStatus() != SampleOrderStatus.CANCELED, "已取消的打样单不能完成");
        order.complete();
        sampleOrderRepository.save(order);
        return sampleOrderRepository.findByIdWithItemsAndCharges(order.getId())
            .map(sampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(readOnly = true)
    public Optional<SampleOrderDto> getById(Long id) {
        return sampleOrderRepository.findByIdWithItemsAndCharges(id).map(sampleOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SampleOrderDto> query(SampleOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(SampleOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (r, q, b) -> b.like(r.get(SampleOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getRoundNo()), (r, q, b) -> b.like(r.get(SampleOrder.Fields.roundNo), "%" + query.getRoundNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (r, q, b) -> b.equal(r.get(SampleOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (r, q, b) -> b.equal(r.get(SampleOrder.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get(SampleOrder.Fields.status), query.getStatus()))
            .getSpec();
        return sampleOrderRepository.findAll(spec, pageable).map(sampleOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SampleOrderDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(SampleOrder.class)
            .and((r, q, b) -> b.like(r.get(SampleOrder.Fields.no).as(String.class), "%" + keyword + "%"));
        return sampleOrderRepository.findAll(spec.getSpec(), pageable).map(sampleOrderConverter::toDto);
    }
}
