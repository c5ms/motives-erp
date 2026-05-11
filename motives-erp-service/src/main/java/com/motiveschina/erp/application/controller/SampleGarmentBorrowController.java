package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.SampleGarmentBorrowRecordConverter;
import com.motiveschina.erp.application.model.command.*;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowDto;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowRecordDto;
import com.motiveschina.erp.application.model.query.SampleGarmentBorrowQuery;
import com.motiveschina.erp.application.model.query.SampleGarmentBorrowRecordQuery;
import com.motiveschina.erp.application.service.SampleGarmentBorrowService;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowRecordRepository;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "样衣借样单")
@RestController
@RequiredArgsConstructor
public class SampleGarmentBorrowController {

    private final SampleGarmentBorrowService service;
    private final SampleGarmentBorrowRecordRepository recordRepository;
    private final SampleGarmentBorrowRecordConverter recordConverter;

    @Operation(summary = "保存")
    @PostMapping("sampleGarmentBorrow.save")
    public SampleGarmentBorrowDto save(@RequestBody SampleGarmentBorrowCommand command) {
        return service.save(command);
    }

    @Operation(summary = "查询")
    @GetMapping("sampleGarmentBorrow.query")
    public PageResult<SampleGarmentBorrowDto> query(@ParameterObject SampleGarmentBorrowQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = service.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "详情")
    @GetMapping("sampleGarmentBorrow.getById")
    public SampleGarmentBorrowDto getById(@RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("sampleGarmentBorrow.delete")
    public void delete(@RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("sampleGarmentBorrow.submit")
    public void submit(@RequestParam Long id) {
        service.submit(id);
    }

    @Operation(summary = "办结")
    @PostMapping("sampleGarmentBorrow.complete")
    public void complete(@RequestBody SampleGarmentBorrowCompleteCommand command) {
        service.complete(command);
    }

    @Operation(summary = "确认签收")
    @PostMapping("sampleGarmentBorrow.confirmReceived")
    public void confirmReceived(@RequestBody SampleGarmentBorrowReceivedCommand command) {
        service.confirmReceived(command);
    }

    @Operation(summary = "归还")
    @PostMapping("sampleGarmentBorrow.giveBack")
    public void giveBack(@RequestBody SampleGarmentBorrowGiveBackCommand command) {
        service.giveBack(command);
    }

    @Operation(summary = "确认丢失")
    @PostMapping("sampleGarmentBorrow.confirmLost")
    public void confirmLost(@RequestBody SampleGarmentBorrowLostCommand command) {
        service.confirmLost(command);
    }

    @Operation(summary = "延期")
    @PostMapping("sampleGarmentBorrow.extendDueDate")
    public void extendDueDate(@RequestParam Long id, @RequestParam LocalDate newDueDate) {
        service.extendDueDate(id, newDueDate);
    }

    @Operation(summary = "查询借样记录")
    @GetMapping("sampleGarmentBorrow.queryByStockId")
    public List<SampleGarmentBorrowDto> queryByStockId(@RequestParam Long stockId) {
        return service.queryByStockId(stockId);
    }

    @Operation(summary = "查询操作记录")
    @GetMapping("sampleGarmentBorrow.getRecords")
    @Transactional(readOnly = true)
    public List<SampleGarmentBorrowRecordDto> getRecords(@RequestParam Long borrowId) {
        var records = recordRepository.findByBorrowIdOrderByOperationTimeDesc(borrowId);
        return recordConverter.toDtoList(records);
    }

    @Operation(summary = "借样跟踪查询")
    @GetMapping("sampleGarmentBorrow.queryRecords")
    @Transactional(readOnly = true)
    public PageResult<SampleGarmentBorrowRecordDto> queryRecords(@ParameterObject SampleGarmentBorrowRecordQuery query,
                                                                   @ParameterObject @PageableDefault(sort = "operationTime", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = recordRepository.queryRecords(
            StringUtils.isNotBlank(query.getBorrowNoKeyword()) ? query.getBorrowNoKeyword() : null,
            StringUtils.isNotBlank(query.getStyleNoKeyword()) ? query.getStyleNoKeyword() : null,
            StringUtils.isNotBlank(query.getBorrowerKeyword()) ? query.getBorrowerKeyword() : null,
            query.getOperationTimeFrom(),
            query.getOperationTimeTo(),
            query.getOperationType(),
            pageable
        );
        return PageResult.of(recordConverter.toDtoList(page.getContent()), page.getTotalElements());
    }
}