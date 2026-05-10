package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.CompleteItemCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentInboundCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentInboundDto;
import com.motiveschina.erp.application.model.query.SampleGarmentInboundQuery;
import com.motiveschina.erp.application.service.SampleGarmentInboundService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "样衣入库单据")
@RestController
@RequiredArgsConstructor
public class SampleGarmentInboundController {

    private final SampleGarmentInboundService service;

    @Operation(summary = "保存")
    @PostMapping("sampleGarmentInbound.save")
    public SampleGarmentInboundDto save(@RequestBody SampleGarmentInboundCommand command) {
        return service.save(command);
    }

    @Operation(summary = "查询")
    @GetMapping("sampleGarmentInbound.query")
    public PageResult<SampleGarmentInboundDto> query(@ParameterObject SampleGarmentInboundQuery query,
                                                       @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = service.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "详情")
    @GetMapping("sampleGarmentInbound.getById")
    public SampleGarmentInboundDto getById(@RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("sampleGarmentInbound.delete")
    public void delete(@RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("sampleGarmentInbound.submit")
    public void submit(@RequestParam Long id) {
        service.submit(id);
    }

    @Operation(summary = "撤回")
    @PostMapping("sampleGarmentInbound.withdraw")
    public SampleGarmentInboundDto withdraw(@RequestParam Long id) {
        return service.withdraw(id);
    }

    @Operation(summary = "办结")
    @PostMapping("sampleGarmentInbound.complete")
    public void complete(@RequestParam Long id, @RequestBody List<CompleteItemCommand> commands) {
        service.complete(id, commands);
    }

    @Operation(summary = "关闭")
    @PostMapping("sampleGarmentInbound.close")
    public void close(@RequestParam Long id) {
        service.close(id);
    }
}