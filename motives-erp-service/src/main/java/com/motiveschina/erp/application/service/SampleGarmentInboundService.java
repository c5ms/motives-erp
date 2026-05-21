package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleGarmentInboundConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.application.model.command.SampleGarmentInboundCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentInboundCompleteCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentInboundLineCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentInboundDto;
import com.motiveschina.erp.application.model.query.SampleGarmentInboundQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundLine;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundOrder;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundOrderRepository;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SampleGarmentInboundService {

    private final SampleGarmentInboundOrderRepository repository;
    private final SampleGarmentInboundConverter converter;
    private final StockManager stockManager;
    private final StyleRepository styleRepository;
    private final CustomerRepository customerRepository;
    private final WarehouseRepository warehouseRepository;

    @Transactional
    public SampleGarmentInboundDto save(SampleGarmentInboundCommand command) {
        SampleGarmentInboundOrder entity;
        if (command.getId() != null) {
            entity = repository.require(command.getId(), "入库单据不存在");
            AssertionUtils.must(entity.getStatus() == SampleGarmentInboundStatus.DRAFT, "只有草稿状态可编辑");
        } else {
            entity = new SampleGarmentInboundOrder();
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_GARMENT_INBOUND));
            entity.setStatus(SampleGarmentInboundStatus.DRAFT);
        }

        entity.setSource(command.getSource());
        entity.setRemark(command.getRemark());
        if (command.getStyleId() != null) {
            entity.setStyle(styleRepository.getReferenceById(command.getStyleId()));
        }
        if (command.getCustomerId() != null) {
            entity.setCustomer(customerRepository.getReferenceById(command.getCustomerId()));
        }
        if (command.getWarehouseId() != null) {
            entity.setWarehouse(warehouseRepository.getReferenceById(command.getWarehouseId()));
        }

        if (command.getItems() != null) {
            var existingLines = entity.getLines();
            var existingLineMap = existingLines.stream()
                .filter(line -> line.getId() != null)
                .collect(Collectors.toMap(
                    SampleGarmentInboundLine::getId,
                    Function.identity()
                ));
            var commandLineIds = command.getItems().stream()
                .filter(item -> item.getId() != null)
                .map(SampleGarmentInboundLineCommand::getId)
                .collect(Collectors.toSet());

            existingLines.removeIf(line -> line.getId() != null && !commandLineIds.contains(line.getId()));

            for (SampleGarmentInboundLineCommand lineCommand : command.getItems()) {
                if (lineCommand.getId() != null && existingLineMap.containsKey(lineCommand.getId())) {
                    var existingLine = existingLineMap.get(lineCommand.getId());
                    existingLine.setColor(lineCommand.getColor());
                    existingLine.setSize(lineCommand.getSize());
                    existingLine.setComposition(lineCommand.getComposition());
                    existingLine.setQty(lineCommand.getQty());
                    existingLine.setUnitPrice(lineCommand.getUnitPrice());
                } else {
                    SampleGarmentInboundLine line = new SampleGarmentInboundLine();
                    line.setColor(lineCommand.getColor());
                    line.setSize(lineCommand.getSize());
                    line.setComposition(lineCommand.getComposition());
                    line.setQty(lineCommand.getQty());
                    line.setUnitPrice(lineCommand.getUnitPrice());
                    entity.addLine(line);
                }
            }
        }

        return converter.toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<SampleGarmentInboundDto> query(SampleGarmentInboundQuery query, Pageable pageable) {
        Specification<SampleGarmentInboundOrder> spec = buildSpec(query);
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public SampleGarmentInboundDto getById(Long id) {
        return converter.toDto(repository.findById(id).orElse(null));
    }

    @Transactional
    public void delete(Long id) {
        var entity = repository.require(id, "入库单据不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentInboundStatus.DRAFT, "只有草稿状态可删除");
        repository.delete(entity);
    }

    @Transactional
    public void submit(Long id) {
        var entity = repository.require(id, "入库单据不存在");
        entity.submit();
        repository.save(entity);
    }

    @Transactional
    public SampleGarmentInboundDto withdraw(Long id) {
        var entity = repository.require(id, "入库单据不存在");
        entity.withdraw();
        return converter.toDto(repository.save(entity));
    }

    @Transactional
    public void approve(Long id) {
        var entity = repository.require(id, "入库单据不存在");
        entity.approve();
        repository.save(entity);
    }

    @Transactional
    public void reject(Long id) {
        var entity = repository.require(id, "入库单据不存在");
        entity.reject();
        repository.save(entity);
    }

    @Transactional
    public void complete(SampleGarmentInboundCompleteCommand command) {
        var entity = repository.require(command.getId(), "入库单据不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentInboundStatus.APPROVED, "只有已审核通过状态可办结");
        stockManager.recordSampleGarmentInbound(entity, command);
        entity.complete();
        repository.save(entity);
    }

    @Transactional
    public void cancelComplete(Long id) {
        var entity = repository.require(id, "入库单据不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentInboundStatus.EXECUTED, "只有已办结状态可撤销办结");
        stockManager.cancelSampleGarmentInbound(entity);
        entity.cancelComplete();
        repository.save(entity);
    }

    @Transactional
    public void close(Long id) {
        var entity = repository.require(id, "入库单据不存在");
        entity.close();
        repository.save(entity);
    }

    private Specification<SampleGarmentInboundOrder> buildSpec(SampleGarmentInboundQuery query) {
        return Specifications.query(SampleGarmentInboundOrder.class)
            .and(StringUtils.isNotBlank(query.getNoKeyword()), (root, q, b) -> b.like(root.get("no"), "%" + query.getNoKeyword() + "%"))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(query.getSource() != null, (root, q, b) -> b.equal(root.get("source"), query.getSource()))
            .getSpec();
    }
}