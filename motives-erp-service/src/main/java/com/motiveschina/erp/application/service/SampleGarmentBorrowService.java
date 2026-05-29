package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleGarmentBorrowConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.application.model.command.SampleGarmentBorrowCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentBorrowCompleteCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentBorrowLineCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentBorrowRecordCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowDto;
import com.motiveschina.erp.application.model.query.SampleGarmentBorrowQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowLine;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowOrder;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowOrderRepository;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecord;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecordRepository;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SampleGarmentBorrowService {

    private final SampleGarmentBorrowOrderRepository repository;
    private final SampleGarmentBorrowRecordRepository recordRepository;
    private final SampleGarmentBorrowConverter converter;
    private final StockManager stockManager;
    private final WarehouseRepository warehouseRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;
    private final StockRepository stockRepository;

    @Transactional
    public SampleGarmentBorrowDto save(SampleGarmentBorrowCommand command) {
        SampleGarmentBorrowOrder entity;
        if (command.getId() != null) {
            entity = repository.require(command.getId(), "借样单不存在");
            AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.DRAFT, "只有草稿状态可编辑");
        } else {
            entity = new SampleGarmentBorrowOrder();
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_GARMENT_BORROW));
            entity.setStatus(SampleGarmentBorrowStatus.DRAFT);
        }

        entity.setBorrowTarget(command.getBorrowTarget());
        entity.setBorrower(command.getBorrower());
        entity.setBorrowDate(command.getBorrowDate());
        entity.setReason(command.getReason());
        entity.setReturnDueDate(command.getReturnDueDate());

        if (command.getWarehouseId() != null) {
            entity.setWarehouse(warehouseRepository.getReferenceById(command.getWarehouseId()));
        }
        if (command.getCustomerId() != null) {
            entity.setCustomer(customerRepository.getReferenceById(command.getCustomerId()));
        }
        if (command.getFactoryId() != null) {
            entity.setFactory(factoryRepository.getReferenceById(command.getFactoryId()));
        }
        if (command.getSupplierId() != null) {
            entity.setSupplier(supplierRepository.getReferenceById(command.getSupplierId()));
        }

        if (command.getItems() != null) {
            var existingLines = entity.getLines();
            var existingLineMap = existingLines.stream()
                .filter(line -> line.getId() != null)
                .collect(Collectors.toMap(
                    SampleGarmentBorrowLine::getId,
                    Function.identity()
                ));
            var commandLineIds = command.getItems().stream()
                .filter(item -> item.getId() != null)
                .map(SampleGarmentBorrowLineCommand::getId)
                .collect(Collectors.toSet());

            existingLines.removeIf(line -> line.getId() != null && !commandLineIds.contains(line.getId()));

            for (SampleGarmentBorrowLineCommand lineCommand : command.getItems()) {
                if (lineCommand.getId() != null && existingLineMap.containsKey(lineCommand.getId())) {
                    var existingLine = existingLineMap.get(lineCommand.getId());
                    existingLine.setBorrowQty(lineCommand.getBorrowQty());
                    if (lineCommand.getStockId() != null) {
                        existingLine.setStock(stockRepository.getReferenceById(lineCommand.getStockId()));
                    }
                } else {
                    SampleGarmentBorrowLine line = new SampleGarmentBorrowLine();
                    line.setBorrowQty(lineCommand.getBorrowQty());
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
    public Page<SampleGarmentBorrowDto> query(SampleGarmentBorrowQuery query, Pageable pageable) {
        Specification<SampleGarmentBorrowOrder> spec = buildSpec(query);
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public SampleGarmentBorrowDto getById(Long id) {
        return converter.toDto(repository.findById(id).orElse(null));
    }

    @Transactional
    public void delete(Long id) {
        var entity = repository.require(id, "借样单不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.DRAFT, "只有草稿状态可删除");
        repository.delete(entity);
    }

    @Transactional
    public void submit(Long id) {
        var entity = repository.require(id, "借样单不存在");
        AssertionUtils.must(CollectionUtils.isNotEmpty(entity.getLines()), "借样单明细不能为空");
        for (SampleGarmentBorrowLine line : entity.getLines()) {
            AssertionUtils.must(line.getBorrowQty() != null && line.getBorrowQty() > 0, "借出数量必须大于0");
        }
        validateStockAvailability(entity);
        entity.setStatus(SampleGarmentBorrowStatus.EFFECTIVE);
        repository.save(entity);
    }

    @Transactional
    public void approve(Long id) {
        var entity = repository.require(id, "借样单不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.EFFECTIVE, "只有已提交状态可审批");
        stockManager.recordSampleGarmentBorrow(entity);
        entity.setStatus(SampleGarmentBorrowStatus.APPROVED);
        repository.save(entity);
    }

    @Transactional
    public void complete(SampleGarmentBorrowCompleteCommand command) {
        var entity = repository.require(command.getId(), "借样单不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.EFFECTIVE, "只有已生效状态可办结");

        for (SampleGarmentBorrowRecordCommand recordCommand : command.getRecords()) {
            var line = entity.getLines().stream()
                .filter(l -> l.getId().equals(recordCommand.getBorrowLineId()))
                .findFirst()
                .orElse(null);
            AssertionUtils.mustNotNull(line, "借样明细不存在");

            int currentReturned = line.getReturnedQty() != null ? line.getReturnedQty() : 0;
            int currentLost = line.getLostQty() != null ? line.getLostQty() : 0;
            int borrowQty = line.getBorrowQty() != null ? line.getBorrowQty() : 0;

            switch (recordCommand.getOperationType()) {
                case RETURN -> {
                    int newReturned = currentReturned + recordCommand.getQty();
                    AssertionUtils.must(newReturned + currentLost <= borrowQty, "归还数量超出借出数量");
                    line.setReturnedQty(newReturned);
                }
                case LOST -> {
                    int newLost = currentLost + recordCommand.getQty();
                    AssertionUtils.must(currentReturned + newLost <= borrowQty, "丢失数量超出借出数量");
                    line.setLostQty(newLost);
                }
            }

            SampleGarmentBorrowRecord record = new SampleGarmentBorrowRecord();
            record.setBorrowId(entity.getId());
            record.setBorrowLineId(recordCommand.getBorrowLineId());
            record.setOperationType(recordCommand.getOperationType());
            record.setQty(recordCommand.getQty());
            record.setRemark(recordCommand.getRemark());
            record.setOperationTime(LocalDateTime.now());
            recordRepository.save(record);
        }

        AssertionUtils.must(entity.isFinished(), "归还量+丢失量还未达到借出量，不可办结");
        entity.setStatus(SampleGarmentBorrowStatus.COMPLETED);
        repository.save(entity);
    }

    @Transactional
    public void finish(Long id) {
        var entity = repository.require(id, "借样单不存在");
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.APPROVED, "只有已审核状态可办结");
        AssertionUtils.must(entity.isFinished(), "归还量+丢失量还未达到借出量，不可办结");
        entity.setStatus(SampleGarmentBorrowStatus.COMPLETED);
        repository.save(entity);
    }

    private void validateStockAvailability(SampleGarmentBorrowOrder entity) {
        for (SampleGarmentBorrowLine line : entity.getLines()) {
            if (line.getStock() == null || line.getBorrowQty() == null || line.getBorrowQty() <= 0) {
                continue;
            }
            var stock = stockRepository.require(line.getStock().getId());
            AssertionUtils.must(!Boolean.TRUE.equals(stock.getLocked()), "库存已被锁定，无法借出");
            BigDecimal availableQty = stock.getQuantity() != null ? stock.getQuantity().getAvailableQty() : BigDecimal.ZERO;
            BigDecimal qty = BigDecimal.valueOf(line.getBorrowQty());
            AssertionUtils.must(availableQty.compareTo(qty) >= 0, "库存不足，stockId=" + stock.getId() + " 可用数量：" + availableQty + "，借出数量：" + qty);
        }
    }

    private Specification<SampleGarmentBorrowOrder> buildSpec(SampleGarmentBorrowQuery query) {
        return Specifications.query(SampleGarmentBorrowOrder.class)
            .and(StringUtils.isNotBlank(query.getNoKeyword()), (root, q, b) -> b.like(root.get("no"), "%" + query.getNoKeyword() + "%"))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(query.getBorrowTarget() != null, (root, q, b) -> b.equal(root.get("borrowTarget"), query.getBorrowTarget()))
            .getSpec();
    }
}
