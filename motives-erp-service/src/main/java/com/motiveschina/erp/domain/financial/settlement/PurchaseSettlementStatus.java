package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PurchaseSettlementStatus implements DomainEnum {
    DRAFT(SettlementProgress.ONGOING),
    EFFECTIVE(SettlementProgress.COMPLETED),
    CANCELED(SettlementProgress.ONGOING);

    private final SettlementProgress progress;
}
