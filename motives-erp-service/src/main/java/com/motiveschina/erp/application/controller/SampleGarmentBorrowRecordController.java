package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.SampleGarmentBorrowRecordCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowRecordDto;
import com.motiveschina.erp.application.model.query.SampleGarmentBorrowRecordQuery;
import com.motiveschina.erp.application.service.SampleGarmentBorrowRecordService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "样衣借出操作记录")
@RestController
@RequiredArgsConstructor
public class SampleGarmentBorrowRecordController {

    private final SampleGarmentBorrowRecordService service;

    @Operation(summary = "归还操作")
    @PostMapping("sampleGarmentBorrowRecord.return")
    public SampleGarmentBorrowRecordDto returnRecord(@Valid @RequestBody SampleGarmentBorrowRecordCommand command) {
        return service.returnRecord(command);
    }

    @Operation(summary = "丢失操作")
    @PostMapping("sampleGarmentBorrowRecord.lost")
    public SampleGarmentBorrowRecordDto lostRecord(@Valid @RequestBody SampleGarmentBorrowRecordCommand command) {
        return service.lostRecord(command);
    }

    @Operation(summary = "找回丢失操作")
    @PostMapping("sampleGarmentBorrowRecord.recover")
    public SampleGarmentBorrowRecordDto recoverRecord(@Valid @RequestBody SampleGarmentBorrowRecordCommand command) {
        return service.recoverRecord(command);
    }

    @Operation(summary = "查询操作记录列表")
    @GetMapping("sampleGarmentBorrowRecord.query")
    public PageResult<SampleGarmentBorrowRecordDto> query(@ParameterObject SampleGarmentBorrowRecordQuery query,
                                                           @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.query(query, pageable);
    }
}
