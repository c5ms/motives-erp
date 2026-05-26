package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.ShipmentBookingConverter;
import com.motiveschina.erp.application.converter.ShipmentFeeConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.ShipmentBookingDto;
import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.query.ShipmentBookingQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingStatus;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFee;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderGood;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderGoodRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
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
public class ShipmentBookingService {

    private final ShipmentBookingRepository shipmentBookingRepository;
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final ShipmentOrderGoodRepository shipmentOrderGoodRepository;
    private final ShipmentFeeRepository shipmentFeeRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final CompanyRepository companyRepository;
    private final ForwarderRepository forwarderRepository;
    private final ShipmentBookingConverter shipmentBookingConverter;
    private final ShipmentFeeConverter shipmentFeeConverter;
    private final ShipmentOrderConverter shipmentOrderConverter;

    @Transactional(readOnly = true)
    public Page<ShipmentBookingDto> query(ShipmentBookingQuery query, Pageable pageable) {
        var spec = Specifications.query(ShipmentBooking.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ShipmentBooking.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ShipmentBooking.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get(ShipmentBooking.Fields.goodType), query.getGoodType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ShipmentBooking.Fields.status), query.getStatus()))
            .and(CollectionUtil.isNotEmpty(query.getStatuses()), (root, q, b) -> root.get(ShipmentBooking.Fields.status).in(query.getStatuses()))
            .and(Objects.nonNull(query.getWarehouseDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(ShipmentBooking.Fields.warehouseDate), query.getWarehouseDateFrom()))
            .and(Objects.nonNull(query.getWarehouseDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(ShipmentBooking.Fields.warehouseDate), query.getWarehouseDateTo()))
            .and(Objects.nonNull(query.getDeliveryDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(ShipmentBooking.Fields.deliveryDate), query.getDeliveryDateFrom()))
            .and(Objects.nonNull(query.getDeliveryDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(ShipmentBooking.Fields.deliveryDate), query.getDeliveryDateTo()))
            .getSpec();
        var page = shipmentBookingRepository.findAll(spec, pageable);
        return page.map(shipmentBookingConverter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public List<ShipmentBookingDto> search(String keyword) {
        var spec = Specifications.query(ShipmentBooking.class)
            .and((r, q, b) -> b.or(
                b.like(r.get(ShipmentBooking.Fields.no).as(String.class), "%" + keyword + "%")
            ))
            .getSpec();
        var page = shipmentBookingRepository.findAll(spec, PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "id")));
        return page.map(shipmentBookingConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ShipmentBookingDto getById(Long id) {
        var booking = shipmentBookingRepository.require(id);
        var dto = shipmentBookingConverter.toDto(booking);
        var fees = shipmentFeeRepository.findByBookingId(id);
        dto.setFees(shipmentFeeConverter.toDtoList(fees));

        // 1. 查询关联的出运单列表
        var shipmentOrders = shipmentOrderRepository.findByBookingId(id);
        // 2. 为每个出运单加载货物明细并转换为DTO
        var shipmentOrderDtos = shipmentOrders.stream()
            .map(order -> {
                var orderDto = shipmentOrderConverter.toDto(order);
                // 3. 加载货物明细
                var goods = shipmentOrderGoodRepository.findByShipmentOrderId(order.getId());
                orderDto.setGoods(goods.stream().map(shipmentOrderConverter::toGoodDto).toList());
                return orderDto;
            })
            .toList();
        dto.setShipmentOrders(shipmentOrderDtos);

        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto save(ShipmentBookingDto dto) {
        var booking = Optional.ofNullable(dto.getId())
            .map(shipmentBookingRepository::require)
            .orElseGet(ShipmentBooking::new);

        if (booking.isNew()) {
            // 1. 必填字段校验
            AssertionUtils.must(dto.getCustomerId() != null, "客户必填");
            AssertionUtils.must(dto.getGoodType() != null, "货物类型必填");
            AssertionUtils.must(dto.getConsigneeType() != null, "收货方类型必填");
            // 2. 生成单号
            booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_BOOKING));
            // 3. 设置客户、货物类型（创建后不可修改）
            booking.setCustomer(customerRepository.require(dto.getCustomerId()));
            booking.setGoodType(dto.getGoodType());
            booking.setStatus(ShipmentBookingStatus.DRAFT);
        } else {
            // 规则：仅草稿可编辑基本信息
            AssertionUtils.must(
                booking.getStatus() == ShipmentBookingStatus.DRAFT,
                "仅草稿可编辑基本信息"
            );
        }

        // DRAFT状态可编辑全部字段
        if (booking.getStatus() == ShipmentBookingStatus.DRAFT) {
            booking.setProductName(dto.getProductName());
            booking.setProductNameEn(dto.getProductNameEn());
            booking.setInvoiceNos(dto.getInvoiceNos());
            booking.setPortOfLoading(dto.getPortOfLoading());
            booking.setPortOfDestination(dto.getPortOfDestination());

            // 规则：根据收货方类型自动填充收货人信息
            booking.setConsigneeType(dto.getConsigneeType());
            if (dto.getConsigneeType() == ConsigneeType.CUSTOMER) {
                AssertionUtils.must(dto.getConsigneeCustomerId() != null, "收货方客户必填");
                var consigneeCustomer = customerRepository.require(dto.getConsigneeCustomerId());
                booking.setConsigneeCustomer(consigneeCustomer);
                booking.setConsigneeFactory(null);
                booking.setConsignee(consigneeCustomer.getName());
                booking.setConsigneeEn(consigneeCustomer.getNameEn());
                booking.setConsigneeAddress(consigneeCustomer.getAddressEn());
            } else if (dto.getConsigneeType() == ConsigneeType.FACTORY) {
                AssertionUtils.must(dto.getConsigneeFactoryId() != null, "收货方工厂必填");
                var consigneeFactory = factoryRepository.require(dto.getConsigneeFactoryId());
                booking.setConsigneeFactory(consigneeFactory);
                booking.setConsigneeCustomer(null);
                booking.setConsignee(consigneeFactory.getName());
                booking.setConsigneeEn(consigneeFactory.getNameEn());
                booking.setConsigneeAddress(consigneeFactory.getAddressEn());
            }

            booking.setNotifier(dto.getNotifier());
            booking.setLoadingContact(dto.getLoadingContact());
            booking.setWarehouseDate(dto.getWarehouseDate());
            booking.setDeliveryDate(dto.getDeliveryDate());
            booking.setContainerType(dto.getContainerType());
            booking.setContainerQuantity(dto.getContainerQuantity());
            booking.setTransportType(dto.getTransportType());
            booking.setTotalEstimatedQty(dto.getTotalEstimatedQty());
            booking.setTotalEstimatedWeight(dto.getTotalEstimatedWeight());
            booking.setTotalEstimatedVolume(dto.getTotalEstimatedVolume());
            booking.setFeeAllocationMethod(dto.getFeeAllocationMethod());
            booking.setRemark(dto.getRemark());
        }

        var saved = shipmentBookingRepository.save(booking);
        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var booking = shipmentBookingRepository.require(id);
        // 规则：仅草稿可删除
        AssertionUtils.must(booking.getStatus() == ShipmentBookingStatus.DRAFT, "仅草稿可删除");
        // 规则：已关联出运单不可删除
        var linkedOrders = shipmentOrderRepository.findByBookingId(id);
        AssertionUtils.must(linkedOrders.isEmpty(), "已关联出运单不可删除");
        shipmentBookingRepository.delete(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto submit(Long id) {
        var booking = shipmentBookingRepository.require(id);
        // 规则：仅草稿可提交
        AssertionUtils.must(booking.getStatus() == ShipmentBookingStatus.DRAFT, "仅草稿可提交");
        // 规则：提交时必须关联出运单
        var linkedOrders = shipmentOrderRepository.findByBookingId(id);
        AssertionUtils.must(!linkedOrders.isEmpty(), "请关联出运单");
        // 规则：DRAFT → SUBMITTED
        booking.submit();
        var saved = shipmentBookingRepository.save(booking);
        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto accept(Long id) {
        var booking = shipmentBookingRepository.require(id);
        // 规则：仅已提交可受理
        AssertionUtils.must(booking.getStatus() == ShipmentBookingStatus.SUBMITTED, "仅已提交可受理");
        // 规则：SUBMITTED → BOOKING
        booking.accept();
        var saved = shipmentBookingRepository.save(booking);
        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto complete(Long id) {
        var booking = shipmentBookingRepository.require(id);
        // 规则：仅订舱中可确认订舱
        AssertionUtils.must(booking.getStatus() == ShipmentBookingStatus.BOOKING, "仅订舱中可确认订舱");
        // 规则：BOOKING → BOOKED
        booking.confirm();
        var saved = shipmentBookingRepository.save(booking);
        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto revoke(Long id) {
        var booking = shipmentBookingRepository.require(id);
        // 规则：仅已提交可撤销
        AssertionUtils.must(booking.getStatus() == ShipmentBookingStatus.SUBMITTED, "仅已提交可撤销");
        // 规则：SUBMITTED → DRAFT
        booking.revoke();
        var saved = shipmentBookingRepository.save(booking);
        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void linkShipmentOrders(Long bookingId, List<Long> shipmentOrderIds) {
        var booking = shipmentBookingRepository.require(bookingId);
        // 规则：仅草稿可关联出运单
        AssertionUtils.must(booking.getStatus() == ShipmentBookingStatus.DRAFT, "仅草稿可关联出运单");

        CollectionUtil.emptyIfNull(shipmentOrderIds).forEach(orderId -> {
            var order = shipmentOrderRepository.require(orderId);
            // 规则：只有生效状态的出运单可关联
            AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.EFFECTIVE, "只有生效状态的出运单可关联");
            // 规则：出运单未关联其他订舱单
            AssertionUtils.must(order.getBooking() == null, "出运单已关联其他订舱单");
            // 规则：校验客户一致性
            AssertionUtils.must(
                Objects.equals(booking.getCustomer().getId(), order.getBuyerCustomer() != null ? order.getBuyerCustomer().getId() : null),
                "出运单买方客户与订舱单客户不一致"
            );
            // 规则：校验货物类型一致性
            AssertionUtils.must(
                booking.getGoodType() == order.getGoodType(),
                "出运单货物类型与订舱单货物类型不一致"
            );
            order.setBooking(booking);
            shipmentOrderRepository.save(order);
        });

        // 汇总关联出运单的信息
        summarizeFromShipmentOrders(bookingId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void unlinkShipmentOrders(Long bookingId, List<Long> shipmentOrderIds) {
        var booking = shipmentBookingRepository.require(bookingId);
        // 规则：仅草稿可取消关联出运单
        AssertionUtils.must(booking.getStatus() == ShipmentBookingStatus.DRAFT, "仅草稿可取消关联出运单");

        CollectionUtil.emptyIfNull(shipmentOrderIds).forEach(orderId -> {
            var order = shipmentOrderRepository.require(orderId);
            // 规则：出运单必须关联当前订舱单
            AssertionUtils.must(order.getBooking() != null && order.getBooking().getId().equals(bookingId), "出运单未关联当前订舱单");
            order.setBooking(null);
            shipmentOrderRepository.save(order);
        });

        // 汇总关联出运单的信息
        summarizeFromShipmentOrders(bookingId);
    }

    @Transactional(readOnly = true)
    public List<ShipmentOrderDto> listAvailableShipmentOrders(Long bookingId) {
        var booking = shipmentBookingRepository.require(bookingId);
        // 1. 查询所有生效状态的出运单
        var allOrders = shipmentOrderRepository.findAll().stream()
            .filter(order -> order.getStatus() == ShipmentOrderStatus.EFFECTIVE)
            .filter(order -> order.getBooking() == null)
            .toList();
        // 2. 根据订舱单客户和货物类型过滤
        var matchedOrders = allOrders.stream()
            .filter(order -> Objects.equals(booking.getCustomer().getId(), order.getBuyerCustomer() != null ? order.getBuyerCustomer().getId() : null))
            .filter(order -> booking.getGoodType() == order.getGoodType())
            .toList();
        // 3. 转换为DTO
        return matchedOrders.stream()
            .map(shipmentOrderConverter::toDto)
            .toList();
    }

    private void summarizeFromShipmentOrders(Long bookingId) {
        var booking = shipmentBookingRepository.require(bookingId);
        var linkedOrders = shipmentOrderRepository.findByBookingId(bookingId);

        if (!linkedOrders.isEmpty()) {
            // 汇总发票号
            var invoiceNos = linkedOrders.stream()
                .map(ShipmentOrder::getInvoiceNo)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .toList();
            booking.setInvoiceNos(invoiceNos);

            // 汇总客户（取第一个出运单的客户）
            var firstOrder = linkedOrders.get(0);
            if (booking.getCustomer() == null) {
                booking.setCustomer(firstOrder.getBuyerCustomer());
            }
        } else {
            booking.setInvoiceNos(List.of());
        }

        shipmentBookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<ShipmentFeeDto> findFees(Long bookingId) {
        var fees = shipmentFeeRepository.findByBookingId(bookingId);
        return shipmentFeeConverter.toDtoList(fees);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ShipmentFeeDto> saveFees(Long bookingId, List<ShipmentFeeDto> fees) {
        var booking = shipmentBookingRepository.require(bookingId);
        // 规则：仅订舱中和已订舱可编辑费用
        AssertionUtils.must(
            booking.getStatus() == ShipmentBookingStatus.BOOKING
                || booking.getStatus() == ShipmentBookingStatus.BOOKED,
            "仅订舱中和已订舱可编辑费用"
        );

        // 规则：校验费用数据
        for (var fee : CollectionUtil.emptyIfNull(fees)) {
            AssertionUtils.must(fee.getCompanyId() != null, "往来账户必填");
            AssertionUtils.must(fee.getExpectedAmount() != null && fee.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0, "预计金额必须大于0");
        }

        // 删除旧费用
        shipmentFeeRepository.deleteByBookingId(bookingId);

        // 保存新费用
        var savedFees = CollectionUtil.emptyIfNull(fees).stream()
            .map(dto -> {
                var entity = new ShipmentFee();
                entity.setBooking(booking);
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

    @Transactional(rollbackFor = Exception.class)
    public ShipmentFeeDto addFee(Long bookingId, ShipmentFeeDto feeDto) {
        var booking = shipmentBookingRepository.require(bookingId);
        // 规则：仅订舱中和已订舱可添加费用
        AssertionUtils.must(
            booking.getStatus() == ShipmentBookingStatus.BOOKING
                || booking.getStatus() == ShipmentBookingStatus.BOOKED,
            "仅订舱中和已订舱可添加费用"
        );

        // 规则：校验费用数据
        AssertionUtils.must(feeDto.getCompanyId() != null, "往来账户必填");
        AssertionUtils.must(feeDto.getExpectedAmount() != null && feeDto.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0, "预计金额必须大于0");

        var entity = new ShipmentFee();
        entity.setBooking(booking);
        entity.setCompany(companyRepository.require(feeDto.getCompanyId()));
        entity.setForwarder(feeDto.getForwarderId() != null ? forwarderRepository.require(feeDto.getForwarderId()) : null);
        entity.setFeeType(feeDto.getFeeType());
        entity.setCurrency(feeDto.getCurrency());
        entity.setExpectedAmount(feeDto.getExpectedAmount());
        entity.setActualAmount(feeDto.getActualAmount());
        entity.setRemark(feeDto.getRemark());
        var saved = shipmentFeeRepository.save(entity);
        return shipmentFeeConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeFee(Long bookingId, Long feeId) {
        var booking = shipmentBookingRepository.require(bookingId);
        // 规则：仅订舱中和已订舱可删除费用
        AssertionUtils.must(
            booking.getStatus() == ShipmentBookingStatus.BOOKING
                || booking.getStatus() == ShipmentBookingStatus.BOOKED,
            "仅订舱中和已订舱可删除费用"
        );

        var fee = shipmentFeeRepository.require(feeId);
        // 规则：费用必须属于当前订舱单
        AssertionUtils.must(fee.getBookingId().equals(bookingId), "费用不属于当前订舱单");
        shipmentFeeRepository.delete(fee);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentFeeDto updateFee(Long bookingId, Long feeId, ShipmentFeeDto feeDto) {
        var booking = shipmentBookingRepository.require(bookingId);
        // 规则：仅订舱中和已订舱可编辑费用
        AssertionUtils.must(
            booking.getStatus() == ShipmentBookingStatus.BOOKING
                || booking.getStatus() == ShipmentBookingStatus.BOOKED,
            "仅订舱中和已订舱可编辑费用"
        );

        var fee = shipmentFeeRepository.require(feeId);
        // 规则：费用必须属于当前订舱单
        AssertionUtils.must(fee.getBookingId().equals(bookingId), "费用不属于当前订舱单");

        fee.setCompany(companyRepository.require(feeDto.getCompanyId()));
        fee.setForwarder(feeDto.getForwarderId() != null ? forwarderRepository.require(feeDto.getForwarderId()) : null);
        fee.setFeeType(feeDto.getFeeType());
        fee.setCurrency(feeDto.getCurrency());
        fee.setExpectedAmount(feeDto.getExpectedAmount());
        fee.setActualAmount(feeDto.getActualAmount());
        fee.setRemark(feeDto.getRemark());
        var saved = shipmentFeeRepository.save(fee);
        return shipmentFeeConverter.toDto(saved);
    }
}
