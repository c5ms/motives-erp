package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleGarmentOutboundConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundCompleteCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundLineCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundReceiveCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundUpdateTrackingNosCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundDto;
import com.motiveschina.erp.application.model.query.SampleGarmentOutboundQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.sample.outbound.SampleGarmentOutboundLine;
import com.motiveschina.erp.domain.sample.outbound.SampleGarmentOutboundOrder;
import com.motiveschina.erp.domain.sample.outbound.SampleGarmentOutboundOrderRepository;
import com.motiveschina.erp.domain.sample.outbound.SampleGarmentOutboundStatus;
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
public class SampleGarmentOutboundService {

    private final SampleGarmentOutboundOrderRepository repository;
    private final SampleGarmentOutboundConverter converter;
    private final StockManager stockManager;
    private final WarehouseRepository warehouseRepository;
    private final StockRepository stockRepository;

    @Transactional
    public SampleGarmentOutboundDto save(SampleGarmentOutboundCommand command) {
        SampleGarmentOutboundOrder entity;
        if (command.getId() != null) {
            entity = repository.require(command.getId(), "出库单不存在");
            AssertionUtils.must(entity.getStatus() == SampleGarmentOutboundStatus.DRAFT, "只有草稿状态可编辑");
        } else {
            entity = new SampleGarmentOutboundOrder();
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_GARMENT_OUTBOUND));
            entity.setStatus(SampleGarmentOutboundStatus.DRAFT);
        }

        entity.setReason(command.getReason());
        if (command.getWarehouseId() != null) {
            entity.setWarehouse(warehouseRepository.getReferenceById(command.getWarehouseId()));
        }

        if (command.getItems() != null) {
            var existingLines = entity.getLines();
            var existingLineMap = existingLines.stream()
                .filter(line -> line.getId() != null)
                .collect(Collectors.toMap(
                    SampleGarmentOutboundLine::getId,
                    Function.identity()
                ));
            var commandLineIds = command.getItems().stream()
                .filter(item -> item.getId() != null)
                .map(SampleGarmentOutboundLineCommand::getId)
                .collect(Collectors.toSet());

            existingLines.removeIf(line -> line.getId() != null && !commandLineIds.contains(line.getId()));

            for (SampleGarmentOutboundLineCommand lineCommand : command.getItems()) {
                if (lineCommand.getId() != null && existingLineMap.containsKey(lineCommand.getId())) {
                    var existingLine = existingLineMap.get(lineCommand.getId());
                    existingLine.setQty(lineCommand.getQty());
                    if (lineCommand.getStockId() != null) {
                        existingLine.setStock(stockRepository.getReferenceById(lineCommand.getStockId()));
                    }
                } else {
                    SampleGarmentOutboundLine line = new SampleGarmentOutboundLine();
                    line.setQty(lineCommand.getQty());
                    if (lineCommand.getStockId() != null) {
                        line.setStock(stockRepository.getReferenceById(lineCommand.getStockId()));
                    }
                    entity.addLine(line);
                }
            }
        }

        return converter.toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<SampleGarmentOutboundDto> query(SampleGarmentOutboundQuery query, Pageable pageable) {
        Specification<SampleGarmentOutboundOrder> spec = buildSpec(query);
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public SampleGarmentOutboundDto getById(Long id) {
        return converter.toDto(repository.findById(id).orElse(null));
    }

    @Transactional
    public void delete(Long id) {
        var entity = repository.require(id, "出库单不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentOutboundStatus.DRAFT, "只有草稿状态可删除");
        repository.delete(entity);
    }

    @Transactional
    public void submit(Long id) {
        var entity = repository.require(id, "出库单不存在");
        stockManager.validateSampleGarmentOutboundStock(entity);
        entity.submit();
        repository.save(entity);
    }

    @Transactional
    public SampleGarmentOutboundDto withdraw(Long id) {
        var entity = repository.require(id, "出库单不存在");
        entity.withdraw();
        return converter.toDto(repository.save(entity));
    }

    @Transactional
    public void approve(Long id) {
        var entity = repository.require(id, "出库单不存在");
        entity.approve();
        repository.save(entity);
    }

    @Transactional
    public void reject(Long id) {
        var entity = repository.require(id, "出库单不存在");
        entity.reject();
        repository.save(entity);
    }

    @Transactional
    public void complete(SampleGarmentOutboundCompleteCommand command) {
        var entity = repository.require(command.getId(), "出库单不存在");
        stockManager.recordSampleGarmentOutbound(entity);
        entity.complete();
        repository.save(entity);
    }

    @Transactional
    public void updateTrackingNos(SampleGarmentOutboundUpdateTrackingNosCommand command) {
        var entity = repository.require(command.getId(), "出库单不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentOutboundStatus.EXECUTED || entity.getStatus() == SampleGarmentOutboundStatus.RECEIVED, "只有已办结或已签收状态可补填快递单号");
        entity.setTrackingNos(command.getTrackingNos());
        repository.save(entity);
    }

    @Transactional
    public void receive(SampleGarmentOutboundReceiveCommand command) {
        var entity = repository.require(command.getId(), "出库单不存在");
        entity.setConfirmRemark(command.getConfirmRemark());
        entity.receive();
        repository.save(entity);
    }

    @Transactional
    public void close(Long id) {
        var entity = repository.require(id, "出库单不存在");
        entity.close();
        repository.save(entity);
    }

    private Specification<SampleGarmentOutboundOrder> buildSpec(SampleGarmentOutboundQuery query) {
        return Specifications.query(SampleGarmentOutboundOrder.class)
            .and(StringUtils.isNotBlank(query.getNoKeyword()), (root, q, b) -> b.like(root.get("no"), "%" + query.getNoKeyword() + "%"))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
    }
}