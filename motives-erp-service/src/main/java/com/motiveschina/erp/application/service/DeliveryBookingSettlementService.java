package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.DeliveryBookingConverter;
import com.motiveschina.erp.application.converter.DeliveryBookingSettlementConverter;
import com.motiveschina.erp.application.converter.DeliveryBookingSettlementFeeConverter;
import com.motiveschina.erp.application.model.command.AddCustomFeeCommand;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementFeeDto;
import com.motiveschina.erp.application.model.query.DeliveryBookingSettlementQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlement;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlementFee;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlementFeeRepository;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlementRepository;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlementStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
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
public class DeliveryBookingSettlementService {

    private final DeliveryBookingSettlementRepository settlementRepository;
    private final DeliveryBookingSettlementFeeRepository settlementFeeRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final DeliveryBookingFeeRepository deliveryBookingFeeRepository;
    private final ForwarderRepository forwarderRepository;
    private final CompanyRepository companyRepository;
    private final DeliveryBookingSettlementConverter converter;
    private final DeliveryBookingSettlementFeeConverter feeConverter;
    private final DeliveryBookingConverter deliveryBookingConverter;

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingSettlementDto create(Long deliveryBookingId, Long payerId, Long payeeId, String currency) {
        var deliveryBooking = deliveryBookingRepository.require(deliveryBookingId);
        var payer = companyRepository.require(payerId);
        var payee = forwarderRepository.require(payeeId);
        
        var settlement = DeliveryBookingSettlement.create(deliveryBooking, payer, payee, currency);
        settlement.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_BOOKING_SETTLEMENT));
        settlementRepository.save(settlement);
        
        return converter.toDto(settlement);
    }

    @Transactional(readOnly = true)
    public List<DeliveryBookingFeeDto> availableFees(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.DRAFT
            || settlement.getStatus() == DeliveryBookingSettlementStatus.CANCELED, 
            "只有草稿或撤销状态可编辑");
        
        var deliveryBookingId = settlement.getDeliveryBooking().getId();
        var payeeId = settlement.getPayee().getId();
        var currency = settlement.getCurrency();
        var linkedFeeIds = new HashSet<>(settlementFeeRepository.findAllLinkedDeliveryBookingFeeIds());
        
        return deliveryBookingFeeRepository.findAll().stream()
            .filter(fee -> fee.getDeliveryBooking().getId().equals(deliveryBookingId))
            .filter(fee -> fee.getForwarder() != null && fee.getForwarder().getId().equals(payeeId))
            .filter(fee -> Objects.equals(fee.getCurrency(), currency))
            .filter(fee -> !Boolean.TRUE.equals(fee.getIsSettled()))
            .filter(fee -> !linkedFeeIds.contains(fee.getId()))
            .map(deliveryBookingConverter::toFeeDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingSettlementDto addFees(Long settlementId, List<Long> feeIds) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.DRAFT
            || settlement.getStatus() == DeliveryBookingSettlementStatus.CANCELED, 
            "只有草稿或撤销状态可编辑");
        
        var fees = deliveryBookingFeeRepository.findAllById(feeIds);
        for (var fee : fees) {
            AssertionUtils.must(fee.getDeliveryBooking().getId().equals(settlement.getDeliveryBooking().getId()),
                "费用不属于该订舱");
            AssertionUtils.must(fee.getForwarder().getId().equals(settlement.getPayee().getId()),
                "费用货代不一致");
            AssertionUtils.must(Objects.equals(fee.getCurrency(), settlement.getCurrency()),
                "费用币种不一致");
            AssertionUtils.must(!Boolean.TRUE.equals(fee.getIsSettled()), 
                "费用已被结算");
            AssertionUtils.must(!settlementFeeRepository.existsByDeliveryBookingFee_Id(fee.getId()),
                "费用已绑定其他结算单");
            
            var settlementFee = DeliveryBookingSettlementFee.from(fee);
            settlement.addFee(settlementFee);
        }
        
        settlement.calculateTotalAmount();
        settlementRepository.save(settlement);
        
        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingSettlementDto removeFee(Long settlementId, Long feeId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.DRAFT
            || settlement.getStatus() == DeliveryBookingSettlementStatus.CANCELED, 
            "只有草稿或撤销状态可编辑");
        
        settlement.removeFee(feeId);
        settlement.calculateTotalAmount();
        settlementRepository.save(settlement);
        
        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingSettlementDto addCustomFee(Long settlementId, AddCustomFeeCommand command) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.DRAFT
            || settlement.getStatus() == DeliveryBookingSettlementStatus.CANCELED, 
            "只有草稿或撤销状态可编辑");
        
        var customFee = DeliveryBookingSettlementFee.createCustom(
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
    public DeliveryBookingSettlementDto updateFee(Long settlementId, Long feeId, 
                                                    DeliveryBookingSettlementFeeDto feeDto) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.DRAFT
            || settlement.getStatus() == DeliveryBookingSettlementStatus.CANCELED, 
            "只有草稿或撤销状态可编辑");
        
        settlement.getSettlementFees().stream()
            .filter(f -> f.hasTheSameId(feeId))
            .findFirst()
            .ifPresent(fee -> {
                if (Boolean.TRUE.equals(fee.getIsCustom())) {
                    if (StrUtil.isNotBlank(feeDto.getFeeType())) {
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
    public DeliveryBookingSettlementDto save(DeliveryBookingSettlementDto dto) {
        var settlement = settlementRepository.require(dto.getId());
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.DRAFT
            || settlement.getStatus() == DeliveryBookingSettlementStatus.CANCELED, 
            "只有草稿或撤销状态可编辑");
        
        settlement.setSettlementDate(dto.getSettlementDate());
        settlement.setSettler(dto.getSettler());
        settlement.setRemark(dto.getRemark());
        settlement.setInvoiceRemark(dto.getInvoiceRemark());
        settlementRepository.save(settlement);
        
        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingSettlementDto submit(Long id) {
        var settlement = settlementRepository.findDetailById(id)
            .orElseThrow(() -> new IllegalArgumentException("结算单不存在: " + id));
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.DRAFT
            || settlement.getStatus() == DeliveryBookingSettlementStatus.CANCELED, 
            "只有草稿或撤销状态可提交");
        
        AssertionUtils.must(settlement.getSettlementDate() != null, "结算日期不能为空");
        AssertionUtils.must(CollUtil.isNotEmpty(settlement.getSettlementFees()), "请先添加费用明细");
        
        for (var fee : settlement.getSettlementFees()) {
            AssertionUtils.must(fee.getActualAmount() != null 
                && fee.getActualAmount().compareTo(java.math.BigDecimal.ZERO) > 0,
                "请填写实际金额");
        }
        
        for (var settlementFee : settlement.getSettlementFees()) {
            if (!Boolean.TRUE.equals(settlementFee.getIsCustom())) {
                var deliveryBookingFee = settlementFee.getDeliveryBookingFee();
                if (deliveryBookingFee != null) {
                    deliveryBookingFee.setIsSettled(true);
                    deliveryBookingFee.setSettlement(settlement);
                    deliveryBookingFeeRepository.save(deliveryBookingFee);
                }
            }
        }
        
        settlement.setStatus(DeliveryBookingSettlementStatus.EFFECTIVE);
        settlementRepository.save(settlement);
        
        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingSettlementDto revoke(Long id) {
        var settlement = settlementRepository.findDetailById(id)
            .orElseThrow(() -> new IllegalArgumentException("结算单不存在: " + id));
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.EFFECTIVE, 
            "只有生效状态可撤销");
        
        for (var settlementFee : settlement.getSettlementFees()) {
            if (!Boolean.TRUE.equals(settlementFee.getIsCustom())) {
                var deliveryBookingFee = settlementFee.getDeliveryBookingFee();
                if (deliveryBookingFee != null) {
                    deliveryBookingFee.setIsSettled(false);
                    deliveryBookingFee.setSettlement(null);
                    deliveryBookingFeeRepository.save(deliveryBookingFee);
                }
            }
        }
        
        if (Boolean.TRUE.equals(settlement.getIsPaid())) {
            settlement.setIsPaid(false);
            settlement.setPaymentRequest(null);
        }
        
        settlement.setStatus(DeliveryBookingSettlementStatus.CANCELED);
        settlementRepository.save(settlement);
        
        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var settlement = settlementRepository.findDetailById(id)
            .orElseThrow(() -> new IllegalArgumentException("结算单不存在: " + id));
        AssertionUtils.must(settlement.getStatus() == DeliveryBookingSettlementStatus.DRAFT
            || settlement.getStatus() == DeliveryBookingSettlementStatus.CANCELED, 
            "只有草稿或撤销状态可删除");
        
        for (var settlementFee : settlement.getSettlementFees()) {
            if (!Boolean.TRUE.equals(settlementFee.getIsCustom())) {
                var deliveryBookingFee = settlementFee.getDeliveryBookingFee();
                if (deliveryBookingFee != null) {
                    deliveryBookingFee.setIsSettled(false);
                    deliveryBookingFee.setSettlement(null);
                    deliveryBookingFeeRepository.save(deliveryBookingFee);
                }
            }
        }
        
        settlementRepository.delete(settlement);
    }

    @Transactional(readOnly = true)
    public DeliveryBookingSettlementDto getById(Long id) {
        var settlement = settlementRepository.findDetailById(id)
            .orElseThrow(() -> new IllegalArgumentException("结算单不存在: " + id));
        return converter.toDto(settlement);
    }

    @Transactional(readOnly = true)
    public Page<DeliveryBookingSettlementDto> query(DeliveryBookingSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(DeliveryBookingSettlement.class)
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(DeliveryBookingSettlement.Fields.no), query.getNo()))
            .and(StrUtil.isNotBlank(query.getDeliveryBookingNo()),
                (root, q, b) -> {
                    var join = root.join(DeliveryBookingSettlement.Fields.deliveryBooking, JoinType.LEFT);
                    return b.like(join.get("no").as(String.class), 
                        "%" + query.getDeliveryBookingNo() + "%");
                })
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(DeliveryBookingSettlement.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getPayerId()),
                (root, q, b) -> b.equal(root.get(DeliveryBookingSettlement.Fields.payer).get("id"), 
                    query.getPayerId()))
            .and(Objects.nonNull(query.getPayeeId()),
                (root, q, b) -> b.equal(root.get(DeliveryBookingSettlement.Fields.payee).get("id"), 
                    query.getPayeeId()))
            .and(Objects.nonNull(query.getDeliveryBookingId()),
                (root, q, b) -> b.equal(root.get(DeliveryBookingSettlement.Fields.deliveryBooking).get("id"), 
                    query.getDeliveryBookingId()))
            .and(StrUtil.isNotBlank(query.getCurrency()),
                (root, q, b) -> b.equal(root.get(DeliveryBookingSettlement.Fields.currency), query.getCurrency()))
            .getSpec();
        
        return settlementRepository.findAll(spec, pageable).map(converter::toDto);
    }
}