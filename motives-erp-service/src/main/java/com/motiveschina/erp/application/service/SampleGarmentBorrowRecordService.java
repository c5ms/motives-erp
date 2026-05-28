package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleGarmentBorrowRecordConverter;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.application.model.command.SampleGarmentBorrowRecordCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowRecordDto;
import com.motiveschina.erp.application.model.query.SampleGarmentBorrowRecordQuery;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowLine;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowLineRepository;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowOrder;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowOrderRepository;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecord;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecordRepository;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecordType;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowStatus;
import com.motiveschina.erp.framework.core.PageResult;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SampleGarmentBorrowRecordService {

    private final SampleGarmentBorrowOrderRepository orderRepository;
    private final SampleGarmentBorrowLineRepository lineRepository;
    private final SampleGarmentBorrowRecordRepository recordRepository;
    private final SampleGarmentBorrowRecordConverter converter;
    private final StockManager stockManager;

    @Transactional
    public SampleGarmentBorrowRecordDto returnRecord(SampleGarmentBorrowRecordCommand command) {
        var line = findBorrowLine(command.getBorrowLineId());
        var order = line.getOrder();

        AssertionUtils.must(order.getStatus() == SampleGarmentBorrowStatus.APPROVED, "只有已审核的借样单可归还");

        int currentReturned = line.getReturnedQty() != null ? line.getReturnedQty() : 0;
        int currentLost = line.getLostQty() != null ? line.getLostQty() : 0;
        int borrowQty = line.getBorrowQty() != null ? line.getBorrowQty() : 0;
        int newReturned = currentReturned + command.getQty();

        AssertionUtils.must(newReturned + currentLost <= borrowQty, "归还数量超出借出数量");

        line.setReturnedQty(newReturned);
        orderRepository.save(order);

        stockManager.recordSampleGarmentReturn(line, command.getQty());

        SampleGarmentBorrowRecord record = createRecord(order.getId(), command, SampleGarmentBorrowRecordType.RETURN);
        recordRepository.save(record);

        return converter.toDto(record);
    }

    @Transactional
    public SampleGarmentBorrowRecordDto lostRecord(SampleGarmentBorrowRecordCommand command) {
        var line = findBorrowLine(command.getBorrowLineId());
        var order = line.getOrder();

        AssertionUtils.must(order.getStatus() == SampleGarmentBorrowStatus.APPROVED, "只有已审核的借样单可标记丢失");

        int currentReturned = line.getReturnedQty() != null ? line.getReturnedQty() : 0;
        int currentLost = line.getLostQty() != null ? line.getLostQty() : 0;
        int borrowQty = line.getBorrowQty() != null ? line.getBorrowQty() : 0;
        int newLost = currentLost + command.getQty();

        AssertionUtils.must(currentReturned + newLost <= borrowQty, "丢失数量超出借出数量");

        line.setLostQty(newLost);
        orderRepository.save(order);

        SampleGarmentBorrowRecord record = createRecord(order.getId(), command, SampleGarmentBorrowRecordType.LOST);
        recordRepository.save(record);

        return converter.toDto(record);
    }

    @Transactional
    public SampleGarmentBorrowRecordDto recoverRecord(SampleGarmentBorrowRecordCommand command) {
        var line = findBorrowLine(command.getBorrowLineId());
        var order = line.getOrder();

        AssertionUtils.must(order.getStatus() == SampleGarmentBorrowStatus.APPROVED, "只有已审核的借样单可找回");

        int currentLost = line.getLostQty() != null ? line.getLostQty() : 0;
        AssertionUtils.must(currentLost >= command.getQty(), "找回数量不能超过已丢失数量");

        int newLost = currentLost - command.getQty();
        line.setLostQty(newLost);

        int currentReturned = line.getReturnedQty() != null ? line.getReturnedQty() : 0;
        line.setReturnedQty(currentReturned + command.getQty());

        orderRepository.save(order);

        stockManager.recordSampleGarmentReturn(line, command.getQty());

        SampleGarmentBorrowRecord record = createRecord(order.getId(), command, SampleGarmentBorrowRecordType.RETURN);
        recordRepository.save(record);

        return converter.toDto(record);
    }

    @Transactional(readOnly = true)
    public PageResult<SampleGarmentBorrowRecordDto> query(SampleGarmentBorrowRecordQuery query, Pageable pageable) {
        Page<SampleGarmentBorrowRecord> page = recordRepository.queryRecords(
            query.getBorrowId(),
            StringUtils.trimToNull(query.getBorrowNoKeyword()),
            StringUtils.trimToNull(query.getStyleNoKeyword()),
            StringUtils.trimToNull(query.getBorrowerKeyword()),
            query.getOperationTimeFrom(),
            query.getOperationTimeTo(),
            query.getOperationType(),
            pageable
        );

        List<SampleGarmentBorrowRecordDto> dtos = page.getContent().stream()
            .map(converter::toDto)
            .toList();

        return PageResult.of(dtos, page.getTotalElements());
    }

    private SampleGarmentBorrowLine findBorrowLine(Long lineId) {
        return lineRepository.require(lineId, "借样明细不存在");
    }

    private SampleGarmentBorrowRecord createRecord(Long borrowId, SampleGarmentBorrowRecordCommand command, SampleGarmentBorrowRecordType type) {
        SampleGarmentBorrowRecord record = new SampleGarmentBorrowRecord();
        record.setBorrowId(borrowId);
        record.setBorrowLineId(command.getBorrowLineId());
        record.setOperationType(type);
        record.setQty(command.getQty());
        record.setRemark(command.getRemark());
        record.setOperationTime(LocalDateTime.now());
        return record;
    }
}
