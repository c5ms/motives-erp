package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialIntercompanyLedgerConverter;
import com.motiveschina.erp.application.model.dto.MaterialIntercompanyLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialIntercompanyLedgerTransactionDto;
import com.motiveschina.erp.application.model.query.MaterialIntercompanyLedgerQuery;
import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyLedger;
import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyLedgerRepository;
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
public class MaterialIntercompanyLedgerService {

    private final MaterialIntercompanyLedgerRepository ledgerRepository;
    private final MaterialIntercompanyLedgerConverter converter;

    @Transactional(readOnly = true)
    public Page<MaterialIntercompanyLedgerDto> query(MaterialIntercompanyLedgerQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialIntercompanyLedger.class)
            .and(Objects.nonNull(query.getMaterialId()),
                (root, q, b) -> b.equal(root.get("material").get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getCustomerId()),
                (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getFactoryId()),
                (root, q, b) -> b.equal(root.get("factory").get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getSellerId()),
                (root, q, b) -> b.equal(root.get("seller").get("id"), query.getSellerId()))
            .and(Objects.nonNull(query.getBuyerId()),
                (root, q, b) -> b.equal(root.get("buyer").get("id"), query.getBuyerId()))
            .getSpec();

        return ledgerRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialIntercompanyLedgerDto> getById(Long id) {
        return ledgerRepository.findWithTransactionsById(id).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialIntercompanyLedgerTransactionDto> listTransactions(Long ledgerId) {
        return ledgerRepository.findWithTransactionsById(ledgerId)
            .map(ledger -> ledger.getTransactions().stream()
                .map(converter::toTransactionDto)
                .toList())
            .orElse(List.of());
    }
}