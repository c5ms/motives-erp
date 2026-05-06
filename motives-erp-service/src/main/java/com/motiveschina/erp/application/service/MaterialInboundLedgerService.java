package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialInboundLedgerConverter;
import com.motiveschina.erp.application.model.dto.MaterialInboundLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialInboundLedgerTransactionDto;
import com.motiveschina.erp.application.model.query.MaterialInboundLedgerQuery;
import com.motiveschina.erp.domain.financial.material.MaterialInboundLedger;
import com.motiveschina.erp.domain.financial.material.MaterialInboundLedgerRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialInboundLedgerService {

    private final MaterialInboundLedgerRepository ledgerRepository;
    private final MaterialInboundLedgerConverter converter;

    @Transactional(readOnly = true)
    public Page<MaterialInboundLedgerDto> query(MaterialInboundLedgerQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialInboundLedger.class)
            .and(Objects.nonNull(query.getProductionScheduleId()),
                (root, q, b) -> b.equal(root.get("productionSchedule").get("id"), query.getProductionScheduleId()))
            .and(Objects.nonNull(query.getMaterialId()),
                (root, q, b) -> b.equal(root.get("material").get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getCustomerId()),
                (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getFactoryId()),
                (root, q, b) -> b.equal(root.get("factory").get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getCompanyId()),
                (root, q, b) -> b.equal(root.get("purchaseOrder").get("company").get("id"), query.getCompanyId()))
            .getSpec();

        return ledgerRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialInboundLedgerDto> getById(Long id) {
        return ledgerRepository.findById(id).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialInboundLedgerTransactionDto> listTransactions(Long ledgerId) {
        return ledgerRepository.findWithTransactionsById(ledgerId)
            .map(ledger -> ledger.getTransactions().stream()
                .map(converter::toTransactionDto)
                .toList())
            .orElse(List.of());
    }
}
