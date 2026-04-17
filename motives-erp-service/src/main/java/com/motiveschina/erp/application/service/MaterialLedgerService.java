package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialLedgerConverter;
import com.motiveschina.erp.application.model.dto.MaterialLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialLedgerTransactionDto;
import com.motiveschina.erp.application.model.query.MaterialLedgerQuery;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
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
public class MaterialLedgerService {

    private final MaterialLedgerRepository ledgerRepository;
    private final MaterialLedgerConverter converter;

    @Transactional(readOnly = true)
    public Page<MaterialLedgerDto> query(MaterialLedgerQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialLedger.class)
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
            .and(Objects.nonNull(query.getBuyerId()),
                (root, q, b) -> b.equal(root.get("buyer").get("id"), query.getBuyerId()))
            .and(Objects.nonNull(query.getIsOverseas()),
                (root, q, b) -> b.equal(root.get("isOverseas"), query.getIsOverseas()))
            .getSpec();

        return ledgerRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialLedgerDto> getById(Long id) {
        return ledgerRepository.findById(id).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialLedgerTransactionDto> listTransactions(Long ledgerId) {
        return ledgerRepository.findWithTransactionsById(ledgerId)
            .map(ledger -> ledger.getTransactions().stream()
                .map(converter::toTransactionDto)
                .toList())
            .orElse(List.of());
    }
}