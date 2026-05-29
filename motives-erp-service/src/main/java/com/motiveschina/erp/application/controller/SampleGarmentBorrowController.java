package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.SampleGarmentBorrowCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentBorrowCompleteCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowDto;
import com.motiveschina.erp.application.model.query.SampleGarmentBorrowQuery;
import com.motiveschina.erp.application.service.SampleGarmentBorrowService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "样衣借出单据")
@RestController
@RequiredArgsConstructor
public class SampleGarmentBorrowController {

    private final SampleGarmentBorrowService service;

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

    @Operation(summary = "审批")
    @PostMapping("sampleGarmentBorrow.approve")
    public void approve(@RequestParam Long id) {
        service.approve(id);
    }

    @Operation(summary = "办结")
    @PostMapping("sampleGarmentBorrow.complete")
    public void complete(@RequestBody SampleGarmentBorrowCompleteCommand command) {
        service.complete(command);
    }

    @Operation(summary = "办结（简化版，仅改变状态）")
    @PostMapping("sampleGarmentBorrow.finish")
    public void finish(@RequestParam Long id) {
        service.finish(id);
    }
}
