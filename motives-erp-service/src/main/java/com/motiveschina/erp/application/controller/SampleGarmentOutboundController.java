package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.SampleGarmentOutboundCompleteCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundConfirmCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundDto;
import com.motiveschina.erp.application.model.query.SampleGarmentOutboundQuery;
import com.motiveschina.erp.application.service.SampleGarmentOutboundService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@Tag(name = "样衣出库单据")
@RestController
@RequiredArgsConstructor
public class SampleGarmentOutboundController {

    private final SampleGarmentOutboundService service;

    @Operation(summary = "保存")
    @PostMapping("sampleGarmentOutbound.save")
    public SampleGarmentOutboundDto save(@RequestBody SampleGarmentOutboundCommand command) {
        return service.save(command);
    }

    @Operation(summary = "查询")
    @GetMapping("sampleGarmentOutbound.query")
    public PageResult<SampleGarmentOutboundDto> query(@ParameterObject SampleGarmentOutboundQuery query,
                                                       @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = service.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "详情")
    @GetMapping("sampleGarmentOutbound.getById")
    public SampleGarmentOutboundDto getById(@RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("sampleGarmentOutbound.delete")
    public void delete(@RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("sampleGarmentOutbound.submit")
    public void submit(@RequestParam Long id) {
        service.submit(id);
    }

    @Operation(summary = "撤回")
    @PostMapping("sampleGarmentOutbound.withdraw")
    public SampleGarmentOutboundDto withdraw(@RequestParam Long id) {
        return service.withdraw(id);
    }

    @Operation(summary = "办结")
    @PostMapping("sampleGarmentOutbound.complete")
    public void complete(@RequestBody SampleGarmentOutboundCompleteCommand command) {
        service.complete(command);
    }

    @Operation(summary = "签收确认")
    @PostMapping("sampleGarmentOutbound.confirm")
    public void confirm(@RequestBody SampleGarmentOutboundConfirmCommand command) {
        service.confirm(command);
    }
}