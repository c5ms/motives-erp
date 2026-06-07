package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.LogisticsSettlementConverter;
import com.motiveschina.erp.application.converter.ShipmentFeeConverter;
import com.motiveschina.erp.application.model.command.AddCustomFeeCommand;
import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementDto;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementFeeDto;
import com.motiveschina.erp.application.model.query.LogisticsSettlementQuery;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeRepository;
import com.motiveschina.erp.domain.shipment.logistics.BulkShipmentOrderRepository;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlement;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementFee;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.criteria.JoinType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LogisticsSettlementService {

    private final LogisticsSettlementRepository settlementRepository;
    private final LogisticsSettlementFeeRepository settlementFeeRepository;
    private final BulkShipmentOrderRepository bulkShipmentOrderRepository;
    private final ShipmentFeeRepository shipmentFeeRepository;
    private final ForwarderRepository forwarderRepository;
    private final CompanyRepository companyRepository;
    private final LogisticsSettlementConverter converter;
    private final ShipmentFeeConverter shipmentFeeConverter;

    @Transactional(rollbackFor = Exception.class)
    public LogisticsSettlementDto create(Long bulkShipmentOrderId, Long payerId, Long payeeId, String currency) {
        var bulkShipmentOrder = bulkShipmentOrderRepository.require(bulkShipmentOrderId);
        var payer = companyRepository.require(payerId);
        var payee = forwarderRepository.require(payeeId);

        var settlement = LogisticsSettlement.create(bulkShipmentOrder, payer, payee, currency);
        settlement.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_LOGISTICS_SETTLEMENT));
        settlementRepository.save(settlement);

        return converter.toDto(settlement);
    }

    @Transactional(readOnly = true)
    public List<ShipmentFeeDto> availableFees(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var bulkShipmentOrder = settlement.getBulkShipmentOrder();
        var booking = bulkShipmentOrder != null ? bulkShipmentOrder.getBooking() : null;
        var bookingId = booking != null ? booking.getId() : null;
        var payeeId = settlement.getPayee().getId();
        var currency = settlement.getCurrency();
        var linkedFeeIds = new HashSet<>(settlementFeeRepository.findAllLinkedShipmentFeeIds());

        return shipmentFeeRepository.findAll().stream()
            .filter(fee -> fee.getBooking() != null && fee.getBooking().getId().equals(bookingId))
            .filter(fee -> fee.getForwarder() != null && fee.getForwarder().getId().equals(payeeId))
            .filter(fee -> Objects.equals(fee.getCurrency(), currency))
            .filter(fee -> !Boolean.TRUE.equals(fee.getIsSettled()))
            .filter(fee -> !linkedFeeIds.contains(fee.getId()))
            .map(shipmentFeeConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsSettlementDto addFees(Long settlementId, List<Long> feeIds) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var bulkShipmentOrder2 = settlement.getBulkShipmentOrder();
        var booking = bulkShipmentOrder2 != null ? bulkShipmentOrder2.getBooking() : null;
        var bookingId = booking != null ? booking.getId() : null;

        var fees = shipmentFeeRepository.findAllById(feeIds);
        for (var fee : fees) {
            AssertionUtils.must(fee.getBooking() != null && fee.getBooking().getId().equals(bookingId),
                "费用不属于该订舱");
            AssertionUtils.must(fee.getForwarder().getId().equals(settlement.getPayee().getId()),
                "费用货代不一致");
            AssertionUtils.must(Objects.equals(fee.getCurrency(), settlement.getCurrency()),
                "费用币种不一致");
            AssertionUtils.must(!Boolean.TRUE.equals(fee.getIsSettled()),
                "费用已被结算");
            AssertionUtils.must(!settlementFeeRepository.existsByShipmentFee_Id(fee.getId()),
                "费用已绑定其他结算单");

            var settlementFee = LogisticsSettlementFee.from(fee);
            settlement.addFee(settlementFee);
        }

        settlement.calculateTotalAmount();
        settlementRepository.save(settlement);

        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsSettlementDto removeFee(Long settlementId, Long feeId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        settlement.removeFee(feeId);
        settlement.calculateTotalAmount();
        settlementRepository.save(settlement);

        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsSettlementDto addCustomFee(Long settlementId, AddCustomFeeCommand command) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var customFee = LogisticsSettlementFee.createCustom(
            command.getFeeType(),
            command.getExpectedAmount(),
            command.getActualAmount(),
            command.getRemark()
        );
        settlement.addFee(customFee);
        settlement.calculateTotalAmount();
        settlementRepository.save(settlement);

        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsSettlementDto updateFee(Long settlementId, Long feeId, LogisticsSettlementFeeDto feeDto) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        settlement.getSettlementFees().stream()
            .filter(f -> f.hasTheSameId(feeId))
            .findFirst()
            .ifPresent(fee -> {
                if (Boolean.TRUE.equals(fee.getIsCustom())) {
                    if (feeDto.getFeeType() != null) {
                        fee.setFeeType(feeDto.getFeeType());
                    }
                    fee.setExpectedAmount(feeDto.getExpectedAmount());
                }
                fee.setActualAmount(feeDto.getActualAmount());
                fee.setRemark(feeDto.getRemark());
            });

        settlement.calculateTotalAmount();
        settlementRepository.save(settlement);

        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsSettlementDto save(LogisticsSettlementDto dto) {
        var settlement = settlementRepository.require(dto.getId());
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        settlement.setSettlementDate(dto.getSettlementDate());
        settlement.setRemark(dto.getRemark());
        settlement.setInvoiceRemark(dto.getInvoiceRemark());
        settlementRepository.save(settlement);

        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsSettlementDto submit(Long id) {
        var settlement = settlementRepository.findDetailById(id)
            .orElseThrow(() -> new IllegalArgumentException("结算单不存在: " + id));
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可提交");

        AssertionUtils.must(settlement.getSettlementDate() != null, "结算日期不能为空");
        AssertionUtils.must(CollUtil.isNotEmpty(settlement.getSettlementFees()), "请先添加费用明细");

        for (var fee : settlement.getSettlementFees()) {
            AssertionUtils.must(fee.getActualAmount() != null
                && fee.getActualAmount().compareTo(java.math.BigDecimal.ZERO) > 0,
                "请填写实际金额");
        }

        for (var settlementFee : settlement.getSettlementFees()) {
            if (!Boolean.TRUE.equals(settlementFee.getIsCustom())) {
                var shipmentFee = settlementFee.getShipmentFee();
                if (shipmentFee != null) {
                    shipmentFee.setIsSettled(true);
                    shipmentFee.setSettlement(settlement);
                    shipmentFeeRepository.save(shipmentFee);
                }
            }
        }

        settlement.setStatus(LogisticsSettlementStatus.EFFECTIVE);
        settlementRepository.save(settlement);

        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsSettlementDto revoke(Long id) {
        var settlement = settlementRepository.findDetailById(id)
            .orElseThrow(() -> new IllegalArgumentException("结算单不存在: " + id));
        AssertionUtils.must(settlement.getStatus() == LogisticsSettlementStatus.EFFECTIVE,
            "只有生效状态可撤销");

        for (var settlementFee : settlement.getSettlementFees()) {
            if (!Boolean.TRUE.equals(settlementFee.getIsCustom())) {
                var shipmentFee = settlementFee.getShipmentFee();
                if (shipmentFee != null) {
                    shipmentFee.setIsSettled(false);
                    shipmentFee.setSettlement(null);
                    shipmentFeeRepository.save(shipmentFee);
                }
            }
        }

        if (Boolean.TRUE.equals(settlement.getIsPaid())) {
            settlement.setIsPaid(false);
            settlement.setPaymentRequest(null);
        }

        settlement.setStatus(LogisticsSettlementStatus.CANCELED);
        settlementRepository.save(settlement);

        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var settlement = settlementRepository.findDetailById(id)
            .orElseThrow(() -> new IllegalArgumentException("结算单不存在: " + id));
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可删除");

        for (var settlementFee : settlement.getSettlementFees()) {
            if (!Boolean.TRUE.equals(settlementFee.getIsCustom())) {
                var shipmentFee = settlementFee.getShipmentFee();
                if (shipmentFee != null) {
                    shipmentFee.setIsSettled(false);
                    shipmentFee.setSettlement(null);
                    shipmentFeeRepository.save(shipmentFee);
                }
            }
        }

        settlementRepository.delete(settlement);
    }

    @Transactional(readOnly = true)
    public LogisticsSettlementDto getById(Long id) {
        var settlement = settlementRepository.findDetailById(id)
            .orElseThrow(() -> new IllegalArgumentException("结算单不存在: " + id));
        return converter.toDto(settlement);
    }

    @Transactional(readOnly = true)
    public Page<LogisticsSettlementDto> query(LogisticsSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(LogisticsSettlement.class)
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(LogisticsSettlement.Fields.no), query.getNo()))
            .and(StrUtil.isNotBlank(query.getBulkShipmentOrderNo()),
                (root, q, b) -> {
                    var join = root.join(LogisticsSettlement.Fields.bulkShipmentOrder, JoinType.LEFT);
                    return b.like(join.get("no").as(String.class),
                        "%" + query.getBulkShipmentOrderNo() + "%");
                })
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(LogisticsSettlement.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getPayerId()),
                (root, q, b) -> b.equal(root.get(LogisticsSettlement.Fields.payer).get("id"),
                    query.getPayerId()))
            .and(Objects.nonNull(query.getPayeeId()),
                (root, q, b) -> b.equal(root.get(LogisticsSettlement.Fields.payee).get("id"),
                    query.getPayeeId()))
            .and(Objects.nonNull(query.getBulkShipmentOrderId()),
                (root, q, b) -> b.equal(root.get(LogisticsSettlement.Fields.bulkShipmentOrder).get("id"),
                    query.getBulkShipmentOrderId()))
            .and(StrUtil.isNotBlank(query.getCurrency()),
                (root, q, b) -> b.equal(root.get(LogisticsSettlement.Fields.currency), query.getCurrency()))
            .getSpec();

        return settlementRepository.findAll(spec, pageable).map(converter::toDto);
    }
}
