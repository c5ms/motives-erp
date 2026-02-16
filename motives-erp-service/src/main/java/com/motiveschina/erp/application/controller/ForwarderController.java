package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ForwarderConverter;
import com.motiveschina.erp.application.model.dto.ForwarderDto;
import com.motiveschina.erp.application.model.query.ForwarderQuery;
import com.motiveschina.erp.application.service.ForwarderService;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "货代公司管理", description = "货代公司的管理接口")
@RequiredArgsConstructor
public class ForwarderController {

    private final ForwarderService forwarderService;
    private final ForwarderConverter forwarderConverter;
    private final ForwarderRepository forwarderRepository;

    @Operation(summary = "保存")
    @PostMapping("forwarder.save")
    public ForwarderDto save(@Valid @RequestBody ForwarderDto dto) {
        var forwarder = forwarderService.save(dto);
        return forwarderConverter.toDto(forwarder);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("forwarder.getById")
    public Optional<ForwarderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return forwarderRepository.findById(id).map(forwarderConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("forwarder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        forwarderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("forwarder.submit")
    public ForwarderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var forwarder = forwarderService.submit(id);
        return forwarderConverter.toDto(forwarder);
    }

    @Operation(summary = "启用")
    @PostMapping("forwarder.enable")
    public ForwarderDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var forwarder = forwarderService.enable(id);
        return forwarderConverter.toDto(forwarder);
    }

    @Operation(summary = "禁用")
    @PostMapping("forwarder.disable")
    public ForwarderDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var forwarder = forwarderService.disable(id);
        return forwarderConverter.toDto(forwarder);
    }

    @Operation(summary = "分页查询")
    @GetMapping("forwarder.query")
    public PageResult<ForwarderDto> query(@ParameterObject ForwarderQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = forwarderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(forwarderConverter::toDto);
    }
}

