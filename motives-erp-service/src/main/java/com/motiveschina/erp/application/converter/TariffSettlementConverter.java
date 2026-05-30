package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.TariffSettlementActionChecker;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementFeeDto;
import com.motiveschina.erp.application.model.vo.BulkCostVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlement;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementFee;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementFeeRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TariffSettlementConverter {

    private final TariffSettlementActionChecker actionChecker;
    private final TariffSettlementFeeConverter feeConverter;
    private final TariffSettlementFeeRepository feeRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;

    public TariffSettlementDto toDto(TariffSettlement settlement) {
        var dto = new TariffSettlementDto();
        dto.setId(settlement.getId());
        dto.setVersion(settlement.getVersion());
        dto.setCreateAt(settlement.getCreateAt());
        dto.setUpdateAt(settlement.getUpdateAt());
        dto.setNo(settlement.getNo() != null ? settlement.getNo().toString() : null);
        dto.setCurrency(settlement.getCurrency());
        dto.setStatus(settlement.getStatus());
        dto.setSettlementDate(settlement.getSettlementDate());
        dto.setSettler(settlement.getSettler());
        dto.setShipmentCount(settlement.getShipmentCount());
        dto.setTotalAmount(settlement.getTotalAmount());
        dto.setTotalFeeAmount(settlement.getTotalFeeAmount());
        dto.setRemark(settlement.getRemark());
dto.setIsPaid(settlement.getIsPaid());

        if (settlement.getCreateBy() != null) {
            dto.setCreateBy(settlement.getCreateBy());
            dingUserRepository.findById(settlement.getCreateBy())
                .ifPresent(user -> {
                    dto.setCreator(user.getName());
                    dingDeptRepository.findByDeptId(user.getDeptId())
                        .ifPresent(dept -> dto.setDepartment(dept.getName()));
                });
        }

        if (settlement.getCustomer() != null) {
            dto.setCustomerId(settlement.getCustomer().getId());
            dto.setCustomerName(settlement.getCustomer().getName());
            dto.setCustomerShortName(settlement.getCustomer().getShortName());
        }

        if (settlement.getCompany() != null) {
            dto.setCompanyId(settlement.getCompany().getId());
            dto.setCompanyName(settlement.getCompany().getName());
            dto.setCompanyShortName(settlement.getCompany().getShortName());
        }

        if (settlement.getPayee() != null) {
            dto.setPayeeId(settlement.getPayee().getId());
            dto.setPayeeName(settlement.getPayee().getName());
            dto.setPayeeShortName(settlement.getPayee().getShortName());
            dto.setPayeeBank(settlement.getPayee().getBank());
            dto.setPayeeBankAccount(settlement.getPayee().getBankAccount());
            dto.setPayeeSwiftCode(settlement.getPayee().getSwiftCode());
        }

        if (settlement.getPaymentRequest() != null) {
            dto.setPaymentRequestId(settlement.getPaymentRequest().getId());
            dto.setPaymentRequestNo(settlement.getPaymentRequest().getNo() != null
                ? settlement.getPaymentRequest().getNo().toString() : null);
        }

        dto.setAction(actionChecker.authorize(settlement));
        return dto;
    }

    public TariffSettlementDto toDtoWithFees(TariffSettlement settlement, List<TariffSettlementFee> fees) {
        var dto = toDto(settlement);
        dto.setFees(fees.stream().map(feeConverter::toDto).toList());
        return dto;
    }

    public TariffSettlementDto toDtoWithShipments(TariffSettlement settlement, List<BulkShipment> shipments) {
        var dto = toDto(settlement);
        dto.setShipments(shipments.stream().map(this::toTariffShipmentDto).toList());
        return dto;
    }

    public TariffSettlementDto toQueryResult(TariffSettlement settlement) {
        var dto = new TariffSettlementDto();
        dto.setId(settlement.getId());
        dto.setVersion(settlement.getVersion());
        dto.setCreateAt(settlement.getCreateAt());
        dto.setUpdateAt(settlement.getUpdateAt());
        dto.setNo(settlement.getNo() != null ? settlement.getNo().toString() : null);
        dto.setCurrency(settlement.getCurrency());
        dto.setStatus(settlement.getStatus());
        dto.setSettlementDate(settlement.getSettlementDate());
        dto.setSettler(settlement.getSettler());
        dto.setShipmentCount(settlement.getShipmentCount());
        dto.setTotalAmount(settlement.getTotalAmount());
        dto.setIsPaid(settlement.getIsPaid());

        if (settlement.getCreateBy() != null) {
            dto.setCreateBy(settlement.getCreateBy());
            dingUserRepository.findById(settlement.getCreateBy())
                .ifPresent(user -> {
                    dto.setCreator(user.getName());
                    dingDeptRepository.findByDeptId(user.getDeptId())
                        .ifPresent(dept -> dto.setDepartment(dept.getName()));
                });
        }

        if (settlement.getCustomer() != null) {
            dto.setCustomerId(settlement.getCustomer().getId());
            dto.setCustomerName(settlement.getCustomer().getName());
            dto.setCustomerShortName(settlement.getCustomer().getShortName());
        }

        if (settlement.getCompany() != null) {
            dto.setCompanyId(settlement.getCompany().getId());
            dto.setCompanyName(settlement.getCompany().getName());
            dto.setCompanyShortName(settlement.getCompany().getShortName());
        }

        if (settlement.getPayee() != null) {
            dto.setPayeeId(settlement.getPayee().getId());
            dto.setPayeeName(settlement.getPayee().getName());
            dto.setPayeeShortName(settlement.getPayee().getShortName());
            dto.setPayeeBank(settlement.getPayee().getBank());
            dto.setPayeeBankAccount(settlement.getPayee().getBankAccount());
            dto.setPayeeSwiftCode(settlement.getPayee().getSwiftCode());
        }

        if (settlement.getPaymentRequest() != null) {
            dto.setPaymentRequestId(settlement.getPaymentRequest().getId());
            dto.setPaymentRequestNo(settlement.getPaymentRequest().getNo() != null
                ? settlement.getPaymentRequest().getNo().toString() : null);
        }

        dto.setAction(actionChecker.authorize(settlement));
        return dto;
    }

    public BulkShipmentDto toTariffShipmentDto(BulkShipment shipment) {
        var dto = new BulkShipmentDto();
        dto.setId(shipment.getId());
        dto.setVersion(shipment.getVersion());
        dto.setNo(shipment.getNo());
        dto.setInvoiceNo(shipment.getInvoiceNo());
        dto.setShipDate(shipment.getShipDate());
        dto.setShipQuantity(shipment.getShipQuantity());
        dto.setTotalAmount(shipment.getTotalAmount());
        dto.setCurrency(shipment.getCurrency());
        dto.setStatus(shipment.getStatus());
        dto.setIsCost(shipment.getIsCost());
        dto.setTariffRate(shipment.getTariffRate());
        dto.setTariffAmount(shipment.getTariffAmount());
        dto.setClearanceUnitPrice(shipment.getClearanceUnitPrice());
        dto.setShippingUnitPrice(shipment.getShippingUnitPrice());
        dto.setForexExchangeAmount(shipment.getForexExchangeAmount());
        dto.setTariffSettlementId(shipment.getTariffSettlementId());
        dto.setTariffSettlementAmount(shipment.getTariffSettlementAmount());
        dto.setIsTariffSettled(shipment.getIsTariffSettled());
        dto.setTariffFeeAmount(shipment.getTariffFeeAmount());

        if (shipment.getStyle() != null) {
            dto.setStyleId(shipment.getStyle().getId());
            var styleVo = new StyleVo();
            styleVo.setId(shipment.getStyle().getId());
            styleVo.setStyleNo(shipment.getStyle().getStyleNo());
            dto.setStyle(styleVo);
        }

        if (shipment.getBulkOrder() != null) {
            dto.setBulkOrderId(shipment.getBulkOrder().getId());
            var bulkOrderVo = new BulkOrderVo();
            bulkOrderVo.setId(shipment.getBulkOrder().getId());
            bulkOrderVo.setPo(shipment.getBulkOrder().getPo());
            dto.setBulkOrder(bulkOrderVo);
        }

        if (shipment.getBulkCost() != null) {
            var bulkCostVo = new BulkCostVo();
            bulkCostVo.setId(shipment.getBulkCost().getId());
            bulkCostVo.setNo(shipment.getBulkCost().getNo());
            bulkCostVo.setStatus(shipment.getBulkCost().getStatus());
            dto.setBulkCost(bulkCostVo);
        }

        if (shipment.getCustomer() != null) {
            var customerVo = new CustomerVo();
            customerVo.setId(shipment.getCustomer().getId());
            customerVo.setName(shipment.getCustomer().getName());
            dto.setCustomer(customerVo);
        }

        if (shipment.getTariffSettlementId() != null) {
            var fees = feeRepository.findByTariffSettlement_IdAndShipment_Id(shipment.getTariffSettlementId(), shipment.getId());
            dto.setTariffFees(fees.stream().map(feeConverter::toDto).toList());
        }
        return dto;
    }
}