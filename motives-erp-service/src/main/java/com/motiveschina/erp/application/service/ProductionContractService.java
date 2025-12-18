package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemDto;
import com.motiveschina.erp.application.model.query.ProductionContractQuery;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.file.SysFileRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.ProductionContract;
import com.motiveschina.erp.domain.production.ProductionContractFilter;
import com.motiveschina.erp.domain.production.ProductionContractItem;
import com.motiveschina.erp.domain.production.ProductionContractRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionContractService {

    private final ProductionContractRepository productionContractRepository;
    private final FactoryRepository factoryRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final ClauseRepository clauseRepository;
    private final SysFileRepository sysFileRepository;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(readOnly = true)
    public Page<ProductionContract> query(ProductionContractQuery query, Pageable pageable) {
        var filter = ProductionContractFilter.builder()
            .factoryId(query.getFactoryId())
            .scheduleId(query.getScheduleId())
            .status(query.getStatus())
            .build();
        return productionContractRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionContract save(ProductionContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(productionContractRepository::require)
            .orElseGet(ProductionContract::new);

        var factory = factoryRepository.require(dto.getFactoryId());
        contract.setFactory(factory);

        if (dto.getCompanyProfileId() != null) {
            var companyProfile = companyProfileRepository.require(dto.getCompanyProfileId());
            contract.setCompanyProfile(companyProfile);
        }

        if (dto.getClauseId() != null) {
            var clause = clauseRepository.require(dto.getClauseId());
            contract.setClause(clause);
            if (clause.getContent() != null) {
                contract.setClauseContent(clause.getContent());
            }
        }

        if (dto.getClauseContent() != null) {
            contract.setClauseContent(dto.getClauseContent());
        }

        if (dto.getContractFileId() != null) {
            var contractFile = sysFileRepository.require(dto.getContractFileId());
            contract.setContractFile(contractFile);
        }

        contract.setSigningPlace(dto.getSigningPlace());

        if (contract.isNew()) {
            contract.init();
        }

        var items = new ArrayList<ProductionContractItem>();
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (ProductionContractItemDto itemDto : dto.getItems()) {
                var item = Optional.ofNullable(itemDto.getId())
                    .map(id -> contract.getItems().stream()
                        .filter(i -> Objects.equals(i.getId(), id))
                        .findFirst()
                        .orElseGet(ProductionContractItem::new))
                    .orElseGet(ProductionContractItem::new);

                item.setContract(contract);
                item.setScheduleId(itemDto.getScheduleId());
                item.setUnitPrice(itemDto.getUnitPrice());
                item.setCurrency(itemDto.getCurrency());

                var schedule = productionScheduleRepository.require(itemDto.getScheduleId());
                item.setQuantity(BigDecimal.valueOf(schedule.getQuantity()));

                item.tidy();
                items.add(item);
            }
        }
        contract.setItems(items);
        contract.tidy();

        return productionContractRepository.save(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var contract = productionContractRepository.require(id);
        AssertionUtils.must(contract.getStatus() == com.motiveschina.erp.domain.production.ProductionContractStatus.PENDING ||
            contract.getStatus() == com.motiveschina.erp.domain.production.ProductionContractStatus.DRAFT,
            ProductionContract.INVALID_STATUS);
        productionContractRepository.delete(contract);
    }
}
