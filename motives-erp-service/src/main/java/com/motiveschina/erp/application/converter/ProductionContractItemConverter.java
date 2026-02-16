package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionContractItemFeeDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionContractItemConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final ModelMapper modelMapper;

    public ProductionContractItemFeeDto toDto(ProductionContractItemFee fee) {
        if (fee == null) return null;
        var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null);
        return new ProductionContractItemFeeDto()
            .setId(fee.getId())
            .setVersion(fee.getVersion())
            .setBulkOrderId(fee.getBulkOrderId())
            .setProductionContractId(fee.getProductionContractItem() != null && fee.getProductionContractItem().getContract() != null ? fee.getProductionContractItem().getContract().getId() : null)
            .setProductionContractItemId(fee.getProductionContractItem() != null ? fee.getProductionContractItem().getId() : null)
            .setFeeType(fee.getFeeType())
            .setAmount(fee.getAmount())
            .setRemark(fee.getRemark())
            .setBulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
            .setBulkOrder(bulkOrderVo);
    }
}
