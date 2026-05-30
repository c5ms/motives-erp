package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.TariffSettlementConverter;
import com.motiveschina.erp.application.converter.TariffSettlementFeeConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.command.ShipmentAmountBatchUpdateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementFeeDto;
import com.motiveschina.erp.application.model.query.TariffSettlementQuery;
import com.motiveschina.erp.domain.bulk.cost.BulkCostStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestRepository;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlement;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementFee;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementRepository;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementStatus;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TariffSettlementService {

    private final TariffSettlementRepository settlementRepository;
    private final TariffSettlementFeeRepository feeRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final ForwarderRepository forwarderRepository;
    private final PaymentRequestRepository paymentRequestRepository;
    private final TariffSettlementConverter converter;
    private final TariffSettlementFeeConverter feeConverter;
    private final BulkShipmentConverter shipmentConverter;

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto create(Long customerId, String currency, Long companyId, Long payeeId) {
        AssertionUtils.must(customerId != null, "客户不能为空");
        AssertionUtils.must(StrUtil.isNotBlank(currency), "币种不能为空");
        AssertionUtils.must(companyId != null, "往来账户不能为空");
        AssertionUtils.must(payeeId != null, "货代不能为空");

        var customer = customerRepository.require(customerId);
        var company = companyRepository.require(companyId);
        var payee = forwarderRepository.require(payeeId);

        var settlement = TariffSettlement.create(customer, currency, company, payee);
        settlement.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_TARIFF_SETTLEMENT));
        settlementRepository.save(settlement);
        return converter.toDto(settlement);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto save(TariffSettlementDto dto) {
        var settlement = settlementRepository.require(dto.getId());
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        settlement.setSettlementDate(dto.getSettlementDate());
        settlement.setSettler(dto.getSettler());
        settlement.setRemark(dto.getRemark());
        settlementRepository.save(settlement);
        return getById(dto.getId());
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableShipments(Long settlementId, LocalDate shipDateStart, LocalDate shipDateEnd) {
        var settlement = settlementRepository.require(settlementId);
        if (settlement.getCustomer() == null) {
            return Collections.emptyList();
        }
        var customerId = settlement.getCustomer().getId();
        List<BulkShipment> shipments;
        if (shipDateStart != null || shipDateEnd != null) {
            shipments = shipmentRepository.findAvailableForTariffSettlementWithDateRange(customerId, shipDateStart, shipDateEnd);
        } else {
            shipments = shipmentRepository.findAvailableForTariffSettlement(customerId);
        }
        return shipments.stream().map(converter::toTariffShipmentDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBoundShipments(Long settlementId) {
        var shipments = shipmentRepository.findByTariffSettlementId(settlementId);
        return shipments.stream().map(converter::toTariffShipmentDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto addShipment(Long settlementId, Long shipmentId) {
        var settlement = settlementRepository.require(settlementId);
        // 规则：只有草稿或撤销状态可编辑
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        // 规则：出货单必须未绑定关税结算单、成本单已提交生效、客户匹配
        AssertionUtils.must(shipment.getTariffSettlementId() == null, "出货单已绑定其他关税结算单");
        AssertionUtils.must(shipment.getBulkCost() != null
            && shipment.getBulkCost().getStatus() == BulkCostStatus.EFFECTIVE, "出货单成本单未提交生效");
        AssertionUtils.must(shipment.getStatus() != null, "出货单状态不能为空");
        AssertionUtils.must(shipment.getCustomer() != null
            && shipment.getCustomer().getId().equals(settlement.getCustomer().getId()), "出货单客户不匹配");

        // 规则：添加出货单时默认以报关税金作为实际税金参考值
        var defaultAmount = shipment.getTariffAmount() != null ? shipment.getTariffAmount() : BigDecimal.ZERO;
        shipment.settleTariff(defaultAmount);
        shipment.setTariffSettlementId(settlement.getId());
        shipmentRepository.save(shipment);

        settlement.setShipmentCount(shipmentRepository.countByTariffSettlementId(settlementId));
        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto removeShipment(Long settlementId, Long shipmentId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getTariffSettlementId() != null
            && shipment.getTariffSettlementId().equals(settlementId), "出货单未关联该结算单");

        shipment.revokeTariffSettlement();
        shipmentRepository.save(shipment);

        // 规则：移除出货单时同步删除关联的费用明细
        feeRepository.deleteByShipment_Id(shipmentId);
        settlement.removeShipmentFees(shipmentId);

        settlement.setShipmentCount(shipmentRepository.countByTariffSettlementId(settlementId));
        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto updateShipmentAmount(Long settlementId, Long shipmentId, BigDecimal amount) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getTariffSettlementId() != null
            && shipment.getTariffSettlementId().equals(settlementId), "出货单未关联该结算单");

        shipment.settleTariff(amount);
        shipmentRepository.save(shipment);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto updateFees(Long settlementId, List<TariffSettlementFeeDto> feeDtos) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        feeRepository.deleteByTariffSettlement_Id(settlementId);
        settlement.getFees().clear();

        for (var dto : feeDtos) {
            var fee = new TariffSettlementFee();
            fee.setTariffSettlement(settlement);
            fee.setFeeType(dto.getFeeType());
            fee.setAmount(dto.getAmount() != null ? dto.getAmount() : BigDecimal.ZERO);
            fee.setRemark(dto.getRemark());
            if (dto.getShipmentId() != null) {
                var shipment = shipmentRepository.getReferenceById(dto.getShipmentId());
                fee.setShipment(shipment);
            }
            settlement.addFee(fee);
        }

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto updateShipmentFees(Long settlementId, Long shipmentId, List<TariffSettlementFeeDto> feeDtos) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getTariffSettlementId() != null
            && shipment.getTariffSettlementId().equals(settlementId), "出货单未关联该结算单");

        feeRepository.deleteByShipment_Id(shipmentId);
        settlement.removeShipmentFees(shipmentId);

        BigDecimal totalFeeAmount = BigDecimal.ZERO;
        for (var dto : feeDtos) {
            var fee = new TariffSettlementFee();
            fee.setTariffSettlement(settlement);
            fee.setShipment(shipment);
            fee.setFeeType(dto.getFeeType());
            fee.setAmount(dto.getAmount() != null ? dto.getAmount() : BigDecimal.ZERO);
            fee.setRemark(dto.getRemark());
            settlement.addFee(fee);
            totalFeeAmount = totalFeeAmount.add(fee.getAmount());
        }

        shipment.setTariffFeeAmount(totalFeeAmount);
        shipmentRepository.save(shipment);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto batchUpdateShipmentAmounts(Long settlementId, ShipmentAmountBatchUpdateCommand command) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        for (var item : command.getItems()) {
            var shipment = shipmentRepository.require(item.getShipmentId());
            AssertionUtils.must(shipment.getTariffSettlementId() != null
                && shipment.getTariffSettlementId().equals(settlementId), "出货单未关联该结算单");

            shipment.settleTariff(item.getAmount());
            shipmentRepository.save(shipment);
        }

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto batchRemoveShipments(Long settlementId, List<Long> shipmentIds) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        for (var shipmentId : shipmentIds) {
            var shipment = shipmentRepository.require(shipmentId);
            AssertionUtils.must(shipment.getTariffSettlementId() != null
                && shipment.getTariffSettlementId().equals(settlementId), "出货单未关联该结算单");

            shipment.revokeTariffSettlement();
            shipmentRepository.save(shipment);

            feeRepository.deleteByShipment_Id(shipmentId);
            settlement.removeShipmentFees(shipmentId);
        }

        settlement.setShipmentCount(shipmentRepository.countByTariffSettlementId(settlementId));
        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto submit(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == TariffSettlementStatus.DRAFT, "只有草稿状态可提交");
        AssertionUtils.must(settlement.getCustomer() != null, "客户不能为空");
        AssertionUtils.must(settlement.getCompany() != null
            && StrUtil.isNotBlank(settlement.getCompany().getUnifiedCode()), "请先完善公司开票信息（纳税识别号）");
        AssertionUtils.must(settlement.getSettlementDate() != null, "结算日期不能为空");

        var shipments = shipmentRepository.findByTariffSettlementId(id);
        AssertionUtils.must(CollUtil.isNotEmpty(shipments), "请先添加出货单");

        for (var shipment : shipments) {
            shipment.markTariffSettled();
            shipmentRepository.save(shipment);
        }

        settlement.setStatus(TariffSettlementStatus.EFFECTIVE);
        settlementRepository.save(settlement);

        return getById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto revoke(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == TariffSettlementStatus.EFFECTIVE, "只有生效状态可撤销");
        AssertionUtils.must(!Boolean.TRUE.equals(settlement.getIsPaid()), "已付款结算不可撤销");

        var shipments = shipmentRepository.findByTariffSettlementId(id);
        for (var shipment : shipments) {
            shipment.setIsTariffSettled(false);
            shipmentRepository.save(shipment);
        }

        settlement.setStatus(TariffSettlementStatus.DRAFT);
        settlementRepository.save(settlement);

        return getById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可删除");

        var shipments = shipmentRepository.findByTariffSettlementId(id);
        for (var shipment : shipments) {
            shipment.revokeTariffSettlement();
            shipmentRepository.save(shipment);
        }

        feeRepository.deleteByTariffSettlement_Id(id);
        settlementRepository.delete(settlement);
    }

    @Transactional(readOnly = true)
    public TariffSettlementDto getById(Long id) {
        return settlementRepository.findById(id).map(converter::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public Page<TariffSettlementDto> query(TariffSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(TariffSettlement.class)
            .and(StrUtil.isNotBlank(query.getKeyword()),
                (root, q, b) -> b.like(root.get(TariffSettlement.Fields.no).as(String.class), "%" + query.getKeyword() + "%"))
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(TariffSettlement.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getCustomerId()),
                (root, q, b) -> b.equal(root.get(TariffSettlement.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(TariffSettlement.Fields.no), query.getNo().toString()))
            .and(query.getCreateAtStart() != null,
                (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(query.getCreateAtEnd() != null,
                (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .and(query.getSettlementDateStart() != null,
                (root, q, b) -> b.greaterThanOrEqualTo(root.get(TariffSettlement.Fields.settlementDate), query.getSettlementDateStart()))
            .and(query.getSettlementDateEnd() != null,
                (root, q, b) -> b.lessThan(root.get(TariffSettlement.Fields.settlementDate), query.getSettlementDateEnd().plusDays(1)))
            .getSpec();
        return settlementRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto attachPayment(Long settlementId, Long paymentRequestId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == TariffSettlementStatus.EFFECTIVE, "只有生效状态可关联付款申请");
        AssertionUtils.must(!Boolean.TRUE.equals(settlement.getIsPaid()), "结算单已付款");

        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        settlement.attachToPaymentRequest(paymentRequest);
        settlementRepository.save(settlement);
        return getById(settlementId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffSettlementDto detachPayment(Long settlementId, Long paymentRequestId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(!Boolean.TRUE.equals(settlement.getIsPaid()), "结算单已付款，无法解除");

        var paymentRequest = paymentRequestRepository.require(paymentRequestId);
        settlement.detachFromPaymentRequest(paymentRequest);
        settlementRepository.save(settlement);
        return getById(settlementId);
    }

    private void recalculateTotalAmount(TariffSettlement settlement) {
        // 公式：总金额 = Σ(出货单实际税金) + Σ(费用明细)
        var shipments = shipmentRepository.findByTariffSettlementId(settlement.getId());
        settlement.calculateTotalAmount(shipments);
    }
}