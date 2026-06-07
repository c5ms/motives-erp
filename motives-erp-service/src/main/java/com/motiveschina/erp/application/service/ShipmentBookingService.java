package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.LogisticsFeeAllocationConverter;
import com.motiveschina.erp.application.converter.ShipmentBookingConverter;
import com.motiveschina.erp.application.converter.ShipmentFeeConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.command.ArrangeWarehouseCommand;
import com.motiveschina.erp.application.model.command.CreateBookingFromShipmentOrderCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.LogisticsFeeAllocationDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.dto.ShipmentBookingDto;
import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.query.ShipmentBookingQuery;
import com.motiveschina.erp.application.service.support.ShipmentFeeAllocator;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.logistics.MaterialPacking;
import com.motiveschina.erp.domain.shipment.logistics.MaterialPackingRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingStatus;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFee;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeAllocationRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeRepository;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShipmentBookingService {

    private final ShipmentBookingRepository shipmentBookingRepository;
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final MaterialPackingRepository materialPackingRepository;
    private final ShipmentFeeRepository shipmentFeeRepository;
    private final ShipmentFeeAllocationRepository feeAllocationRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final ForwarderRepository forwarderRepository;
    private final ShipmentBookingConverter shipmentBookingConverter;
    private final ShipmentFeeConverter shipmentFeeConverter;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final LogisticsFeeAllocationConverter logisticsFeeAllocationConverter;
    private final ShipmentFeeAllocator shipmentFeeAllocator;

    @Transactional(readOnly = true)
    public Page<ShipmentBookingDto> query(ShipmentBookingQuery query, Pageable pageable) {
        var spec = Specifications.query(ShipmentBooking.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ShipmentBooking.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, b) -> b.equal(root.get(ShipmentBooking.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getBusinessMode()), (root, q, b) -> b.equal(root.get(ShipmentBooking.Fields.businessMode), query.getBusinessMode()))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get(ShipmentBooking.Fields.goodType), query.getGoodType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ShipmentBooking.Fields.status), query.getStatus()))
            .and(CollectionUtil.isNotEmpty(query.getStatuses()), (root, q, b) -> root.get(ShipmentBooking.Fields.status).in(query.getStatuses()))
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
        return dto;
    }

    @Transactional(readOnly = true)
    public List<ShipmentOrderDto> listShipmentOrders(Long bookingId) {
        var shipmentOrders = shipmentOrderRepository.findByBookingId(bookingId);
        return shipmentOrders.stream()
            .map(shipmentOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long bookingId) {
        var bulks = bulkShipmentRepository.findByShipmentBookingId(bookingId);
        return bulks.stream().map(bulkShipmentConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto save(ShipmentBookingDto dto) {
        var booking = Optional.ofNullable(dto.getId())
            .map(shipmentBookingRepository::require)
            .orElseGet(ShipmentBooking::new);

        if (booking.isNew()) {
            // 业务申请订舱时填写的字段
            AssertionUtils.must(dto.getCompanyId() != null, "出货账户必填");
            AssertionUtils.must(dto.getBusinessMode() != null, "出货线路必填");
            booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_BOOKING));
            booking.setCompany(companyRepository.require(dto.getCompanyId()));
            booking.setBusinessMode(dto.getBusinessMode());
            booking.setGoodType(dto.getGoodType());
            // 特例：起运港、目的港 - 业务申请时可预填，船务受理时可修改
            booking.setPortOfLoading(dto.getPortOfLoading());
            booking.setPortOfDestination(dto.getPortOfDestination());
            booking.setConsigneeType(dto.getConsigneeType());
            if (dto.getConsigneeCustomerId() != null) {
                booking.setConsigneeCustomer(customerRepository.require(dto.getConsigneeCustomerId()));
            }
            if (dto.getConsigneeFactoryId() != null) {
                booking.setConsigneeFactory(factoryRepository.require(dto.getConsigneeFactoryId()));
            }
            booking.setConsignee(dto.getConsignee());
            booking.setConsigneeEn(dto.getConsigneeEn());
            booking.setConsigneeAddress(dto.getConsigneeAddress());
            booking.setNotifier(dto.getNotifier());
            booking.setContainerType(dto.getContainerType());
            booking.setContainerQuantity(dto.getContainerQuantity());
            booking.setContainerMode(dto.getContainerMode());
            booking.setTransportType(dto.getTransportType());
            booking.setPaymentMethod(dto.getPaymentMethod());
            booking.setIncoterms(dto.getIncoterms());
            booking.setBookingInstruction(dto.getBookingInstruction());
            booking.setStatus(ShipmentBookingStatus.PENDING);
        }

        if (booking.canEditWarehouseFields()) {
            // 船务受理时可编辑的字段
            // 特例：起运港、目的港 - 业务申请时可预填，船务受理时可修改
            booking.setPortOfLoading(dto.getPortOfLoading());
            booking.setPortOfDestination(dto.getPortOfDestination());
            booking.setPackingDate(dto.getPackingDate());
            booking.setWarehouseDate(dto.getWarehouseDate());
            booking.setFeeAllocationMethod(dto.getFeeAllocationMethod());
            booking.setRemark(dto.getRemark());
            booking.setBillOfLadingNo(dto.getBillOfLadingNo());
            booking.setDepartureDate(dto.getDepartureDate());

            // 如果进仓编号有变化，自动为物料装箱明细生成进仓编号
            String oldWarehouseNo = booking.getWarehouseNo();
            String newWarehouseNo = dto.getWarehouseNo();
            if (StringUtils.isNotBlank(newWarehouseNo) && !newWarehouseNo.equals(oldWarehouseNo)) {
                booking.setWarehouseNo(newWarehouseNo);
                booking.setWarehouseAddress(dto.getWarehouseAddress());
                var packings = materialPackingRepository.findByShipmentBookingId(booking.getId());
                packings.forEach(packing -> {
                    packing.setWarehouseNo(newWarehouseNo + "-" + packing.getId());
                    materialPackingRepository.save(packing);
                });
            } else {
                booking.setWarehouseNo(newWarehouseNo);
                booking.setWarehouseAddress(dto.getWarehouseAddress());
            }
        }

        var saved = shipmentBookingRepository.save(booking);
        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var booking = shipmentBookingRepository.require(id);
        AssertionUtils.must(booking.canDelete(), "已完成不可删除");

        var linkedOrders = shipmentOrderRepository.findByBookingId(id);
        linkedOrders.forEach(order -> {
            order.setBooking(null);
            order.updateBookingProgress();
            shipmentOrderRepository.save(order);

            var packings = materialPackingRepository.findByShipmentOrderId(order.getId());
            packings.forEach(packing -> {
                packing.setShipmentBooking(null);
                materialPackingRepository.save(packing);
            });
        });

        shipmentBookingRepository.delete(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto arrangeWarehouse(Long id, ArrangeWarehouseCommand command) {
        var booking = shipmentBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus().isPending(), "仅待订舱可安排进仓");

        booking.setWarehouseNo(command.getWarehouseNo());
        booking.setWarehouseAddress(command.getWarehouseAddress());

        var packings = materialPackingRepository.findByShipmentBookingId(id);
        packings.forEach(packing -> {
            packing.setWarehouseNo(command.getWarehouseNo() + "-" + packing.getId());
            materialPackingRepository.save(packing);
        });

        booking.arrangeWarehouse();
        var saved = shipmentBookingRepository.save(booking);

        var linkedOrders = shipmentOrderRepository.findByBookingId(id);
        linkedOrders.forEach(order -> {
            order.updateBookingProgress();
            shipmentOrderRepository.save(order);
        });

        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto confirmWarehoused(Long id) {
        var booking = shipmentBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus().isWarehousing(), "仅待进仓可确认进仓");
        booking.confirmWarehoused();
        var saved = shipmentBookingRepository.save(booking);

        var linkedOrders = shipmentOrderRepository.findByBookingId(id);
        linkedOrders.forEach(order -> {
            order.updateBookingProgress();
            shipmentOrderRepository.save(order);
        });

        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto complete(Long id) {
        var booking = shipmentBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus().isWarehoused(), "仅已进仓可完成");

        validateFeeAllocationBeforeComplete(booking);

        booking.complete();
        var saved = shipmentBookingRepository.save(booking);

        var linkedOrders = shipmentOrderRepository.findByBookingId(id);
        linkedOrders.forEach(order -> {
            order.updateBookingProgress();
            shipmentOrderRepository.save(order);
        });

        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto revoke(Long id) {
        var booking = shipmentBookingRepository.require(id);
        AssertionUtils.must(
            booking.getStatus().isWarehousing()
                || booking.getStatus().isWarehoused()
                || booking.getStatus().isCompleted(),
            "仅待进仓/已进仓/已完成可撤销"
        );
        booking.revoke();
        var saved = shipmentBookingRepository.save(booking);

        var linkedOrders = shipmentOrderRepository.findByBookingId(id);
        linkedOrders.forEach(order -> {
            order.updateBookingProgress();
            shipmentOrderRepository.save(order);
        });

        return shipmentBookingConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void linkShipmentOrders(Long bookingId, List<Long> shipmentOrderIds) {
        var booking = shipmentBookingRepository.require(bookingId);
        AssertionUtils.must(booking.canLinkShipmentOrders(), "仅待订舱可关联出运单");

        CollectionUtil.emptyIfNull(shipmentOrderIds).forEach(orderId -> {
            var order = shipmentOrderRepository.require(orderId);
            AssertionUtils.must(order.getStatus().isProcessing(), "只有出货中状态的出运单可关联");
            AssertionUtils.must(order.getBooking() == null, "出运单已关联其他订舱单");
            AssertionUtils.must(booking.getGoodType() == GoodType.BULK, "出货单货物类型与订舱单货物类型不一致");
            order.setBooking(booking);
            order.updateBookingProgress();
            shipmentOrderRepository.save(order);

            var packings = materialPackingRepository.findByShipmentOrderId(orderId);
            packings.forEach(packing -> {
                packing.setShipmentBooking(booking);
                materialPackingRepository.save(packing);
            });

            var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
            bulkShipments.forEach(bulk -> {
                bulk.setShipmentBookingId(bookingId);
                bulkShipmentRepository.save(bulk);
            });
        });

        summarizeFromShipmentOrders(bookingId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void unlinkShipmentOrders(Long bookingId, List<Long> shipmentOrderIds) {
        var booking = shipmentBookingRepository.require(bookingId);
        AssertionUtils.must(booking.canLinkShipmentOrders(), "仅待订舱可取消关联出运单");

        CollectionUtil.emptyIfNull(shipmentOrderIds).forEach(orderId -> {
            var order = shipmentOrderRepository.require(orderId);
            AssertionUtils.must(order.getBooking() != null && order.getBooking().getId().equals(bookingId), "出运单未关联当前订舱单");
            order.setBooking(null);
            order.updateBookingProgress();
            shipmentOrderRepository.save(order);

            var packings = materialPackingRepository.findByShipmentOrderId(orderId);
            packings.forEach(packing -> {
                packing.setShipmentBooking(null);
                materialPackingRepository.save(packing);
            });

            var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
            bulkShipments.forEach(bulk -> {
                bulk.setShipmentBookingId(null);
                bulkShipmentRepository.save(bulk);
            });
        });

        summarizeFromShipmentOrders(bookingId);
    }

    @Transactional(readOnly = true)
    public List<ShipmentOrderDto> listAvailableShipmentOrders(Long bookingId) {
        var booking = shipmentBookingRepository.require(bookingId);
        var allOrders = shipmentOrderRepository.findAll().stream()
            .filter(order -> order.getStatus().isProcessing())
            .filter(order -> order.getBooking() == null)
            .toList();
        return allOrders.stream()
            .filter(order -> booking.getGoodType() == GoodType.BULK)
            .map(shipmentOrderConverter::toDto)
            .toList();
    }

    private void summarizeFromShipmentOrders(Long bookingId) {
        var booking = shipmentBookingRepository.require(bookingId);
        var linkedOrders = shipmentOrderRepository.findByBookingId(bookingId);

        if (!linkedOrders.isEmpty()) {
            var invoiceNos = linkedOrders.stream()
                .map(ShipmentOrder::getInvoiceNo)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .toList();
            booking.setInvoiceNos(invoiceNos);

            var allPackings = linkedOrders.stream()
                .flatMap(order -> materialPackingRepository.findByShipmentOrderId(order.getId()).stream())
                .toList();

            booking.setTotalEstimatedQty(allPackings.stream()
                .map(MaterialPacking::getEstimatedQty)
                .filter(Objects::nonNull)
                .reduce(0, Integer::sum));

            booking.setTotalEstimatedWeight(allPackings.stream()
                .map(MaterialPacking::getEstimatedWeight)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

            booking.setTotalEstimatedVolume(allPackings.stream()
                .map(MaterialPacking::getEstimatedVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

            booking.setTotalActualQty(allPackings.stream()
                .map(MaterialPacking::getActualQty)
                .filter(Objects::nonNull)
                .reduce(0, Integer::sum));

            booking.setTotalActualWeight(allPackings.stream()
                .map(MaterialPacking::getActualWeight)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

            booking.setTotalActualVolume(allPackings.stream()
                .map(MaterialPacking::getActualVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        } else {
            booking.setInvoiceNos(List.of());
            booking.setTotalEstimatedQty(null);
            booking.setTotalEstimatedWeight(null);
            booking.setTotalEstimatedVolume(null);
            booking.setTotalActualQty(null);
            booking.setTotalActualWeight(null);
            booking.setTotalActualVolume(null);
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
        AssertionUtils.must(booking.getStatus().isWarehoused(), "只有已进仓可编辑费用");

        for (var fee : CollectionUtil.emptyIfNull(fees)) {
            AssertionUtils.must(fee.getCompanyId() != null, "往来账户必填");
            AssertionUtils.must(fee.getExpectedAmount() != null && fee.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0, "预计金额必须大于0");
        }

        clearOldFeeAllocations(booking);

        shipmentFeeRepository.deleteByBookingId(bookingId);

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

        if (booking.getFeeAllocationMethod() != null) {
            shipmentFeeAllocator.allocate(booking);
        }

        return shipmentFeeConverter.toDtoList(savedFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentFeeDto addFee(Long bookingId, ShipmentFeeDto feeDto) {
        var booking = shipmentBookingRepository.require(bookingId);
        AssertionUtils.must(
            booking.getStatus().isWarehousing()
                || booking.getStatus().isWarehoused()
                || booking.getStatus().isCompleted(),
            "仅待进仓/已进仓/已完成可添加费用"
        );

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
        AssertionUtils.must(
            booking.getStatus().isWarehousing()
                || booking.getStatus().isWarehoused()
                || booking.getStatus().isCompleted(),
            "仅待进仓/已进仓/已完成可删除费用"
        );

        var fee = shipmentFeeRepository.require(feeId);
        AssertionUtils.must(fee.getBookingId().equals(bookingId), "费用不属于当前订舱单");
        shipmentFeeRepository.delete(fee);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentFeeDto updateFee(Long bookingId, Long feeId, ShipmentFeeDto feeDto) {
        var booking = shipmentBookingRepository.require(bookingId);
        AssertionUtils.must(
            booking.getStatus().isWarehousing()
                || booking.getStatus().isWarehoused()
                || booking.getStatus().isCompleted(),
            "仅待进仓/已进仓/已完成可编辑费用"
        );

        var fee = shipmentFeeRepository.require(feeId);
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

    @Transactional(readOnly = true)
    public List<MaterialPackingDto> listMaterialPackings(Long bookingId) {
        var packings = materialPackingRepository.findByShipmentBookingId(bookingId);
        return packings.stream()
            .map(shipmentOrderConverter::toPackingDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPackingDto updateMaterialPacking(Long bookingId, MaterialPackingDto dto) {
        var booking = shipmentBookingRepository.require(bookingId);
        AssertionUtils.must(
            booking.getStatus().isWarehousing()
                || booking.getStatus().isWarehoused()
                || booking.getStatus().isCompleted(),
            "仅待进仓/已进仓/已完成可编辑物料装箱明细"
        );

        var packing = materialPackingRepository.require(dto.getId());
        AssertionUtils.must(
            packing.getShipmentBookingId() != null && packing.getShipmentBookingId().equals(bookingId),
            "物料装箱明细不属于当前订舱单"
        );

        packing.setIsStocked(dto.getIsStocked());
        packing.setActualQty(dto.getActualQty());
        packing.setActualWeight(dto.getActualWeight());
        packing.setActualVolume(dto.getActualVolume());
        var saved = materialPackingRepository.save(packing);

        // 更新订舱单汇总信息
        summarizeFromShipmentOrders(bookingId);

        return shipmentOrderConverter.toPackingDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialPackingDto> batchUpdateMaterialPackings(Long bookingId, List<MaterialPackingDto> dtos) {
        var booking = shipmentBookingRepository.require(bookingId);
        AssertionUtils.must(
            booking.getStatus().isWarehousing()
                || booking.getStatus().isWarehoused()
                || booking.getStatus().isCompleted(),
            "仅待进仓/已进仓/已完成可编辑物料装箱明细"
        );

        var savedPackings = CollectionUtil.emptyIfNull(dtos).stream()
            .map(dto -> {
                var packing = materialPackingRepository.require(dto.getId());
                AssertionUtils.must(
                    packing.getShipmentBookingId() != null && packing.getShipmentBookingId().equals(bookingId),
                    "物料装箱明细不属于当前订舱单"
                );

                packing.setIsStocked(dto.getIsStocked());
                packing.setActualQty(dto.getActualQty());
                packing.setActualWeight(dto.getActualWeight());
                packing.setActualVolume(dto.getActualVolume());
                return materialPackingRepository.save(packing);
            })
            .map(shipmentOrderConverter::toPackingDto)
            .toList();

        // 更新订舱单汇总信息
        summarizeFromShipmentOrders(bookingId);

        return savedPackings;
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto createFromShipmentOrder(CreateBookingFromShipmentOrderCommand command) {
        var order = shipmentOrderRepository.require(command.getShipmentOrderId());

        AssertionUtils.must(order.getStatus().isProcessing(), "只有出货中状态可创建订舱委托");
        AssertionUtils.must(order.getBooking() == null, "出货单已关联订舱单");

        var booking = new ShipmentBooking();
        booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_BOOKING));
        booking.setCompany(order.getCompany());
        booking.setBusinessMode(order.getBusinessMode());
        booking.setGoodType(GoodType.BULK);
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
        if (order.getConsigneeType() == com.motiveschina.erp.domain.core.model.ConsigneeType.CUSTOMER) {
            booking.setConsigneeCustomer(order.getConsigneeCustomer());
        } else if (order.getConsigneeType() == com.motiveschina.erp.domain.core.model.ConsigneeType.FACTORY) {
            booking.setConsigneeFactory(order.getConsigneeFactory());
        }
        booking.setFinalCustomer(order.getFinalCustomer());
        booking.setConsignee(command.getConsignee());
        booking.setConsigneeEn(command.getConsigneeEn());
        booking.setConsigneeAddress(command.getConsigneeAddress());
        booking.setNotifier(command.getNotifier());

        var savedBooking = shipmentBookingRepository.save(booking);

        order.setBooking(savedBooking);
        order.updateBookingProgress();
        shipmentOrderRepository.save(order);

        var packings = materialPackingRepository.findByShipmentOrderId(command.getShipmentOrderId());
        packings.forEach(packing -> {
            packing.setShipmentBooking(savedBooking);
            materialPackingRepository.save(packing);
        });

        var bulkShipments = bulkShipmentRepository.findByShipmentOrderId(command.getShipmentOrderId());
        bulkShipments.forEach(bulk -> {
            bulk.setShipmentBookingId(savedBooking.getId());
            bulkShipmentRepository.save(bulk);
        });

        summarizeFromShipmentOrders(savedBooking.getId());

        return shipmentBookingConverter.toDto(savedBooking);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentBookingDto setWarehouseInfo(Long bookingId, ArrangeWarehouseCommand command) {
        var booking = shipmentBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus().isWarehousing(), "只有待进仓可设置进仓信息");

        booking.setWarehouseNo(command.getWarehouseNo());
        booking.setWarehouseAddress(command.getWarehouseAddress());
        shipmentBookingRepository.save(booking);

        var packings = materialPackingRepository.findByShipmentBookingId(bookingId);

        packings.forEach(packing -> {
            packing.setWarehouseNo(command.getWarehouseNo() + "-" + packing.getId());
            materialPackingRepository.save(packing);
        });

        return shipmentBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public void allocateFees(Long bookingId) {
        var booking = shipmentBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus().isWarehoused(), "只有已进仓可执行费用分摊");
        AssertionUtils.must(booking.getFeeAllocationMethod() != null, "未设置费用分摊方式，无法分摊费用");
        shipmentFeeAllocator.allocate(booking);
    }

    private void validateFeeAllocationBeforeComplete(ShipmentBooking booking) {
        var fees = shipmentFeeRepository.findByBookingId(booking.getId());
        
        var feesWithAmount = fees.stream()
            .filter(fee -> fee.getExpectedAmount() != null 
                && fee.getExpectedAmount().compareTo(BigDecimal.ZERO) > 0)
            .toList();
        
        if (!feesWithAmount.isEmpty()) {
            AssertionUtils.must(booking.getFeeAllocationMethod() != null, 
                "有费用但未设置费用分摊方式，请先设置分摊方式");
            
            var feeIds = feesWithAmount.stream()
                .map(ShipmentFee::getId)
                .toList();
            boolean hasAllocation = feeAllocationRepository.existsByShipmentFeeIdIn(feeIds);
            AssertionUtils.must(hasAllocation, 
                "有费用但未执行费用分摊，请先执行费用分摊");
        }
    }

    private void clearOldFeeAllocations(ShipmentBooking booking) {
        var shipmentOrders = shipmentOrderRepository.findByBookingId(booking.getId());
        for (var order : shipmentOrders) {
            feeAllocationRepository.deleteByShipmentOrderId(order.getId());
        }
    }

    @Transactional(readOnly = true)
    public List<LogisticsFeeAllocationDto> listFeeAllocations(Long bookingId) {
        var booking = shipmentBookingRepository.require(bookingId);
        
        var shipmentOrders = shipmentOrderRepository.findByBookingId(bookingId);
        
        // 1. 通过 ExportOrder 查询（完整路径）
        List<Long> exportOrderIds = new ArrayList<>();
        for (var order : shipmentOrders) {
            var exportOrders = exportOrderRepository.findByShipmentOrderId(order.getId());
            exportOrderIds.addAll(exportOrders.stream().map(ExportOrder::getId).toList());
        }
        
        List<Long> bulkShipmentIds = new ArrayList<>();
        for (var exportOrderId : exportOrderIds) {
            var bulkShipments = bulkShipmentRepository.findByExportOrderId(exportOrderId);
            bulkShipmentIds.addAll(bulkShipments.stream().map(BulkShipment::getId).toList());
        }
        
        // 2. 直接通过 ShipmentOrder 查询（直接路径）
        for (var shipmentOrder : shipmentOrders) {
            var directBulkShipments = bulkShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
            for (var bulk : directBulkShipments) {
                if (!bulkShipmentIds.contains(bulk.getId())) {
                    bulkShipmentIds.add(bulk.getId());
                }
            }
        }
        
        if (bulkShipmentIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        var allocations = feeAllocationRepository.findByBulkShipmentIdInWithDetails(bulkShipmentIds);
        return logisticsFeeAllocationConverter.toDtoList(allocations);
    }
}