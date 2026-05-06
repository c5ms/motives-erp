package com.motiveschina.erp.application.converter;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.sys.profit.ProfitRateRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialShipmentConverter {

    private final ModelMapper modelMapper;
    private final BulkOrderRepository bulkOrderRepository;
    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;
    private final ProfitRateRepository profitRateRepository;

    public MaterialShipmentDto toDto(MaterialShipment shipment) {
        if (shipment == null) return null;
        var receiptItem = shipment.getMaterialBatch();
        var contract = Optional.ofNullable(shipment.getPurchaseOrder())
            .or(() -> Optional.ofNullable(receiptItem)
                .map(MaterialBatch::getPurchaseOrderEntry)
                .map(PurchaseOrderEntry::getPurchaseOrder))
            .orElse(null);
        var dto = modelMapper.map(shipment, MaterialShipmentDto.class)
            .setMaterialBatchId(receiptItem != null ? receiptItem.getId() : null)
            .setMaterialBatch(Optional.ofNullable(receiptItem).map(d -> {
                var vo = modelMapper.map(d, MaterialBatchVo.class);
                if (d.getMaterialReceipt() != null && d.getMaterialReceipt().getNo() != null) {
                    vo.setMaterialReceiptNo(d.getMaterialReceipt().getNo().toString());
                }
                return vo;
            }).orElse(null))
            .setContractId(contract != null ? contract.getId() : null)
            .setContract(Optional.ofNullable(contract).map(c -> modelMapper.map(c, PurchaseOrderVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(shipment.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null));

        if (shipment.getEmlHead() != null) {
            dto.setEmlHeadId(shipment.getEmlHead().getId());
            var emlVo = new SasNptsEmlHeadVo();
            emlVo.setId(shipment.getEmlHead().getId());
            emlVo.setEmlNo(shipment.getEmlHead().getEmlNo());
            emlVo.setEmlType(shipment.getEmlHead().getEmlType());
            emlVo.setBizopEtpsNm(shipment.getEmlHead().getBizopEtpsNm());
            dto.setEmlHead(emlVo);
        }
        dto.setEmlItemNo(shipment.getEmlItemNo());
        dto.setSplitLabel(shipment.getSplitLabel());
        dto.setIncoterms(shipment.getIncoterms());
        dto.setCompany(Optional.ofNullable(contract).map(c -> c.getCompany() != null ? c.getCompany() : null).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null));
        dto.setItemNo(shipment.getItemNo());

        if (shipment.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(shipment.getCustomer(), CustomerVo.class));
        }
        if (shipment.getStyle() != null) {
            dto.setStyle(modelMapper.map(shipment.getStyle(), StyleVo.class));
        }

        dto.setContractUnitPrice(shipment.getContractUnitPrice());
        dto.setSettledUnitPrice(shipment.getSettledUnitPrice());
        dto.setExchangeRate(shipment.getExchangeRate());
        dto.setCustomsUnitPrice(shipment.getCustomsUnitPrice());
        dto.setClearanceUnitPrice(shipment.getClearanceUnitPrice());
        dto.setCostUnitPrice(shipment.getCostUnitPrice());
        dto.setCostRate(shipment.getCostRate());

        if (shipment.getCurrency() != null) {
            dto.setCurrency(shipment.getCurrency());
        } else if (contract != null) {
            dto.setCurrency(contract.getCurrency());
        }

        YearMonth ym = YearMonth.now();
        var cnyRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(
            ym.getYear(), ym.getMonthValue(), Money.CNY);

        if (shipment.getCnyExchangeRate() != null) {
            dto.setCnyExchangeRate(shipment.getCnyExchangeRate());
        } else if (cnyRateOpt.isPresent() && cnyRateOpt.get().getRate() != null) {
            dto.setCnyExchangeRate(cnyRateOpt.get().getRate());
        }

        if (Money.isRmb(dto.getCurrency())) {
            dto.setCnyAmount(shipment.getTotalAmount());
        } else if (shipment.getTotalAmount() != null && shipment.getExchangeRate() != null
            && NumberUtil.isGreater(shipment.getExchangeRate(), BigDecimal.ZERO)
            && cnyRateOpt.isPresent() && cnyRateOpt.get().getRate() != null
            && NumberUtil.isGreater(cnyRateOpt.get().getRate(), BigDecimal.ZERO)) {
            BigDecimal usdAmount = shipment.getTotalAmount().divide(shipment.getExchangeRate(), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            BigDecimal cnyAmount = usdAmount.multiply(cnyRateOpt.get().getRate()).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            dto.setCnyAmount(cnyAmount);
        }

        return dto;
    }
}
