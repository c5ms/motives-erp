package com.motiveschina.erp.application.service.support;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItem;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOtherFee;
import com.motiveschina.erp.domain.purchasev2.PurchaseContract;
import com.motiveschina.erp.domain.purchasev2.PurchaseOtherFee;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import static com.motiveschina.erp.domain.common.material.MaterialCategory.FABRIC;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementManager {


    private final SettlementRepository settlementRepository;


    @Transactional(rollbackFor = Exception.class)
    public void generateSettlement(PurchaseContract contract) {
        AssertionUtils.must(contract != null && contract.getId() != null, Settlement.SETTLEMENT_ERROR);
        //判断是否已经生成过结算项
        var existed = settlementRepository.queryOne(SettlementFilter.builder()
            .purchaserId(contract.getId())
            .build());
        //如果已经生成,幂等跳出
        if (existed.isPresent()) {
            return;
        }
        var settlement = buildSettlement(contract);
        settlementRepository.save(settlement);
    }

    /**
     * 废除结算项
     * @param order
     */
    @Transactional(rollbackFor = Exception.class)
    public void invalidateSettlement(MaterialPurchaseOrder order) {
        AssertionUtils.must(order != null && order.getId() != null, Settlement.SETTLEMENT_ERROR);
        var filter = SettlementFilter.builder()
            .purchaserId(order.getId())
            .build();
        var settlement = settlementRepository.queryOne(filter).orElseThrow(Settlement.SETTLEMENT_NOT_EXIST::toException);
        settlement.invalidate();
        settlementRepository.save(settlement);
    }

    private Settlement buildSettlement(PurchaseContract contract) {
        //结算项类型匹配
        var type = resolveType(contract.getMaterialCategory());
        AssertionUtils.must(type != null, Settlement.SETTLEMENT_TYPE_ERROR);

        var settlement = new Settlement();
        settlement.setPurchaserId(contract.getId());
        settlement.setPurchaseContractNo(contract.getNo().toString());
        settlement.setPurchaseCustomContractNo(contract.getCustomContractNo());
        var fee = settlement.getFee();
        fee.setContractAmount(contract.getPurchaseFee().getTotalAmountWithTax());
        BigDecimal otherFee = contract.getOtherFees().stream()
            .map(PurchaseOtherFee::getOtherFee)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        fee.setOtherAmount(otherFee);
        fee.setTotalAmount(fee.getContractAmount());
        fee.setSettlementAmount(BigDecimal.ZERO);
        fee.setDeductionAmount(BigDecimal.ZERO);
        fee.setAdditionAmount(BigDecimal.ZERO);
        fee.setPaidAmount(BigDecimal.ZERO);
        settlement.setFee(fee);
        settlement.setHasOtherFee(Boolean.FALSE);
        if(fee.getOtherAmount().compareTo(BigDecimal.ZERO)>0){
            settlement.setHasOtherFee(Boolean.TRUE);
        }
        settlement.setOtherFeeSettled(Boolean.FALSE);
        settlement.setType(type);
        settlement.setCurrency(contract.getCurrency());
        settlement.setPaymentMethod(contract.getPaymentMethod());
        settlement.setStatus(SettlementStatus.PENDING);
        if (CollectionUtils.isNotEmpty(contract.getItems())) {
            List<SettlementItem> allSettlementItems = Lists.newArrayList();
            contract.getItems().forEach(item -> {
                if (CollectionUtils.isNotEmpty(item.getDetails())) {
                    allSettlementItems.addAll(buildItem(settlement, item));
                }
            });
            settlement.setItems(allSettlementItems);
        }
        return settlement;
    }
    private List<SettlementItem> buildItem(Settlement settlement, MaterialPurchaseItem item) {
        return item.getDetails().stream()
            .map(detail -> {
                SettlementItem settlementItem = new SettlementItem();
                settlementItem.setSalesOrderId(detail.getSalesOrderId());
                settlementItem.setSettlement(settlement);
                settlementItem.setPurchaseItemId(detail.getId());
                settlementItem.setSettledQuantity(BigDecimal.ZERO);
                return settlementItem;
            })
            .collect(Collectors.toList());
    }

    private SettlementBizType resolveType(MaterialCategory category) {
        return switch (category) {
            case FABRIC -> SettlementBizType.FABRIC_SETTLEMENT;
            case ACCESSORY -> SettlementBizType.ACCESSORY_SETTLEMENT;
        };
    }

}
