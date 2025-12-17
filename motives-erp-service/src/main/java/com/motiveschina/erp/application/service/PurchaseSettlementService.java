package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.PurchaseSettlementConverter;
import com.motiveschina.erp.application.model.command.PurchaseSettlementItemAdjustCommand;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.domain.financial.Settlement;
import com.motiveschina.erp.domain.financial.SettlementFilter;
import com.motiveschina.erp.domain.financial.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseSettlementService {

    private final SettlementRepository settlementRepository;
    private final PurchaseSettlementConverter purchaseSettlementConverter;

    @Transactional(readOnly = true)
    public Page<Settlement> query(PurchaseSettlementQuery query, Pageable pageable) {
        var filter = SettlementFilter.builder()
            .purchaseOrderNo(query.getPurchaseOrderNo())
            .purchaseContractNo(query.getPurchaseContractNo())
            .type(query.getType())
            .status(query.getStatus())
            .build();
        return settlementRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Settlement> items(Long settlementId) {
        return Optional.of(settlementRepository.require(settlementId));
    }

    @Transactional
    public void adjustItems(Long settlementId, List<PurchaseSettlementItemAdjustCommand> commands) {
        if (settlementId == null || commands == null || commands.isEmpty()) {
            return;
        }
        // 目前仅接受前端传入的数据，不做具体业务处理
    }
}

