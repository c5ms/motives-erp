package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.TariffSettlementFeeDto;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementFee;
import org.springframework.stereotype.Component;

@Component
public class TariffSettlementFeeConverter {

    public TariffSettlementFeeDto toDto(TariffSettlementFee fee) {
        var dto = new TariffSettlementFeeDto();
        dto.setId(fee.getId());
        dto.setVersion(fee.getVersion());
        dto.setTariffSettlementId(fee.getTariffSettlement() != null ? fee.getTariffSettlement().getId() : null);
        dto.setShipmentId(fee.getShipment() != null ? fee.getShipment().getId() : null);
        dto.setShipmentNo(fee.getShipment() != null && fee.getShipment().getNo() != null
            ? fee.getShipment().getNo().toString() : null);
        dto.setFeeType(fee.getFeeType());
        dto.setAmount(fee.getAmount());
        dto.setRemark(fee.getRemark());
        return dto;
    }
}