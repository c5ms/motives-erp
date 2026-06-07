package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.TransportFeeConverter;
import com.motiveschina.erp.application.converter.TransportOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.TransportFeeDto;
import com.motiveschina.erp.application.model.dto.TransportOrderDto;
import com.motiveschina.erp.application.model.query.TransportOrderQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.brokerage.TransportFee;
import com.motiveschina.erp.domain.shipment.brokerage.TransportFeeRepository;
import com.motiveschina.erp.domain.shipment.brokerage.TransportOrder;
import com.motiveschina.erp.domain.shipment.brokerage.TransportOrderRepository;
import com.motiveschina.erp.domain.shipment.brokerage.TransportOrderStatus;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.user.UserRepository;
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
public class TransportOrderService {

    private final TransportOrderRepository transportOrderRepository;
    private final TransportFeeRepository transportFeeRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final TransportOrderConverter transportOrderConverter;
    private final TransportFeeConverter transportFeeConverter;

    @Transactional(readOnly = true)
    public Page<TransportOrderDto> query(TransportOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(TransportOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(TransportOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, b) -> b.equal(root.get(TransportOrder.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(TransportOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getTransportMode()), (root, q, b) -> b.equal(root.get(TransportOrder.Fields.transportMode), query.getTransportMode()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(TransportOrder.Fields.status), query.getStatus()))
            .and(CollectionUtil.isNotEmpty(query.getStatuses()), (root, q, b) -> root.get(TransportOrder.Fields.status).in(query.getStatuses()))
            .getSpec();
        var page = transportOrderRepository.findAll(spec, pageable);
        return page.map(transportOrderConverter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public List<TransportOrderDto> search(String keyword) {
        var spec = Specifications.query(TransportOrder.class)
            .and((r, q, b) -> b.or(
                b.like(r.get(TransportOrder.Fields.no).as(String.class), "%" + keyword + "%")
            ))
            .getSpec();
        var page = transportOrderRepository.findAll(spec, PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "id")));
        return page.map(transportOrderConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public TransportOrderDto getById(Long id) {
        var order = transportOrderRepository.require(id);
        var dto = transportOrderConverter.toDto(order);
        var fees = transportFeeRepository.findByTransportOrderId(id);
        dto.setFees(transportFeeConverter.toDtoList(fees));
        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public TransportOrderDto save(TransportOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(transportOrderRepository::require)
            .orElseGet(TransportOrder::new);

        if (order.isNew()) {
            // 1. 校验必填字段
            AssertionUtils.must(dto.getCompanyId() != null, "出货账户必填");
            AssertionUtils.must(dto.getCustomerId() != null, "客户必填");
            AssertionUtils.must(dto.getTransportMode() != null, "运输方式必填");

            // 2. 设置基本信息
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_TRANSPORT_ORDER));
            order.setCompany(companyRepository.require(dto.getCompanyId()));
            order.setCustomer(customerRepository.require(dto.getCustomerId()));
            order.setTransportMode(dto.getTransportMode());
            order.setStatus(TransportOrderStatus.DRAFT);
        }

        // 3. 更新可编辑字段
        if (order.canEdit()) {
            order.setPickupAddress(dto.getPickupAddress());
            order.setPickupContact(dto.getPickupContact());
            order.setPickupContactPhone(dto.getPickupContactPhone());
            order.setDeliveryAddress(dto.getDeliveryAddress());
            order.setDeliveryContact(dto.getDeliveryContact());
            order.setDeliveryContactPhone(dto.getDeliveryContactPhone());
            order.setRequiredCompletionDate(dto.getRequiredCompletionDate());
            order.setGoodsDescription(dto.getGoodsDescription());
            order.setQuantity(dto.getQuantity());
            order.setGrossWeight(dto.getGrossWeight());
            order.setVolume(dto.getVolume());
            order.setGoodsValue(dto.getGoodsValue());
            order.setGoodsValueCurrency(dto.getGoodsValueCurrency());
            order.setTransportReason(dto.getTransportReason());
            order.setFeeBearer(dto.getFeeBearer());
            order.setCreatedDate(dto.getCreatedDate());
        }

        var saved = transportOrderRepository.save(order);
        return transportOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = transportOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "只有草稿可删除");
        transportOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public TransportOrderDto complete(Long id, Long approvedByUserId) {
        var order = transportOrderRepository.require(id);
        AssertionUtils.must(order.getStatus().isDraft(), "只有草稿可完成");

        // 1. 设置审核人
        if (approvedByUserId != null) {
            order.setApprovedBy(userRepository.require(approvedByUserId));
        }

        // 2. 完成委托单
        order.complete();
        var saved = transportOrderRepository.save(order);
        return transportOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public TransportOrderDto revoke(Long id) {
        var order = transportOrderRepository.require(id);
        AssertionUtils.must(order.getStatus().isCompleted(), "只有已完成可撤销");
        order.revoke();
        order.setApprovedBy(null);
        var saved = transportOrderRepository.save(order);
        return transportOrderConverter.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<TransportFeeDto> findFees(Long orderId) {
        var fees = transportFeeRepository.findByTransportOrderId(orderId);
        return transportFeeConverter.toDtoList(fees);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<TransportFeeDto> saveFees(Long orderId, List<TransportFeeDto> fees) {
        var order = transportOrderRepository.require(orderId);
        AssertionUtils.must(order.canEdit(), "只有草稿可编辑费用");

        // 1. 校验费用明细
        for (var fee : CollectionUtil.emptyIfNull(fees)) {
            AssertionUtils.must(fee.getCompanyId() != null, "往来账户必填");
            AssertionUtils.must(fee.getExpectedAmount() != null && fee.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0, "预估金额必须大于0");
        }

        // 2. 删除原有费用
        transportFeeRepository.deleteByTransportOrderId(orderId);

        // 3. 保存新费用
        var savedFees = CollectionUtil.emptyIfNull(fees).stream()
            .map(dto -> {
                var entity = new TransportFee();
                entity.setTransportOrder(order);
                entity.setCompany(companyRepository.require(dto.getCompanyId()));
                entity.setFeeType(dto.getFeeType());
                entity.setCurrency(dto.getCurrency());
                entity.setExpectedAmount(dto.getExpectedAmount());
                entity.setActualAmount(dto.getActualAmount());
                entity.setRemark(dto.getRemark());
                return transportFeeRepository.save(entity);
            })
            .toList();
        return transportFeeConverter.toDtoList(savedFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public TransportFeeDto addFee(Long orderId, TransportFeeDto feeDto) {
        var order = transportOrderRepository.require(orderId);
        AssertionUtils.must(order.canEdit(), "只有草稿可添加费用");

        AssertionUtils.must(feeDto.getCompanyId() != null, "往来账户必填");
        AssertionUtils.must(feeDto.getExpectedAmount() != null && feeDto.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0, "预估金额必须大于0");

        var entity = new TransportFee();
        entity.setTransportOrder(order);
        entity.setCompany(companyRepository.require(feeDto.getCompanyId()));
        entity.setFeeType(feeDto.getFeeType());
        entity.setCurrency(feeDto.getCurrency());
        entity.setExpectedAmount(feeDto.getExpectedAmount());
        entity.setActualAmount(feeDto.getActualAmount());
        entity.setRemark(feeDto.getRemark());
        var saved = transportFeeRepository.save(entity);
        return transportFeeConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public TransportFeeDto updateFee(Long orderId, Long feeId, TransportFeeDto feeDto) {
        var order = transportOrderRepository.require(orderId);
        AssertionUtils.must(order.canEdit(), "只有草稿可编辑费用");

        var fee = transportFeeRepository.require(feeId);
        AssertionUtils.must(fee.getTransportOrderId().equals(orderId), "费用不属于当前委托单");

        fee.setCompany(companyRepository.require(feeDto.getCompanyId()));
        fee.setFeeType(feeDto.getFeeType());
        fee.setCurrency(feeDto.getCurrency());
        fee.setExpectedAmount(feeDto.getExpectedAmount());
        fee.setActualAmount(feeDto.getActualAmount());
        fee.setRemark(feeDto.getRemark());
        var saved = transportFeeRepository.save(fee);
        return transportFeeConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeFee(Long orderId, Long feeId) {
        var order = transportOrderRepository.require(orderId);
        AssertionUtils.must(order.canEdit(), "只有草稿可删除费用");

        var fee = transportFeeRepository.require(feeId);
        AssertionUtils.must(fee.getTransportOrderId().equals(orderId), "费用不属于当前委托单");
        transportFeeRepository.delete(fee);
    }
}
