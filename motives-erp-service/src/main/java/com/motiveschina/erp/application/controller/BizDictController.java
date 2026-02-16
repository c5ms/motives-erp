package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BizDictConverter;
import com.motiveschina.erp.application.model.command.BizDictBatchImportCommand;
import com.motiveschina.erp.application.model.dto.BizDictDto;
import com.motiveschina.erp.application.service.BizDictService;
import com.motiveschina.erp.domain.sys.dictionary.BizDictRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@Tag(name = "业务字典管理", description = "业务字典的管理接口")
@RequiredArgsConstructor
public class BizDictController {

    private final BizDictService bizDictService;
    private final BizDictConverter bizDictConverter;
    private final BizDictRepository bizDictRepository;

    @Operation(summary = "保存")
    @PostMapping("bizDict.save")
    public BizDictDto save(@Valid @RequestBody BizDictDto dto) {
        var bizDict = bizDictService.save(dto);
        return bizDictConverter.toDto(bizDict);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bizDict.getById")
    public Optional<BizDictDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bizDictRepository.findById(id).map(bizDictConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("bizDict.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bizDictService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("bizDict.submit")
    public BizDictDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var bizDict = bizDictService.submit(id);
        return bizDictConverter.toDto(bizDict);
    }

    @Operation(summary = "启用")
    @PostMapping("bizDict.enable")
    public BizDictDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var bizDict = bizDictService.enable(id);
        return bizDictConverter.toDto(bizDict);
    }

    @Operation(summary = "禁用")
    @PostMapping("bizDict.disable")
    public BizDictDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var bizDict = bizDictService.disable(id);
        return bizDictConverter.toDto(bizDict);
    }

    @Operation(summary = "根据字典编码查询")
    @GetMapping("bizDict.listByDictionary")
    public List<BizDictDto> listByDictionary(@Parameter(description = "字典编码") @RequestParam String dictionary) {
        return bizDictService.listByDictionary(dictionary).stream()
            .map(bizDictConverter::toDto)
            .collect(Collectors.toList());
    }


    @Operation(summary = "列出所有字典")
    @GetMapping("bizDict.listAll")
    public List<BizDictDto> listAll() {
        return bizDictService.listAll().stream()
            .map(bizDictConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "批量导入")
    @PostMapping("bizDict.batchImport")
    public List<BizDictDto> batchImport(@Valid @RequestBody BizDictBatchImportCommand command) {
        return bizDictService.batchImport(command).stream()
            .map(bizDictConverter::toDto)
            .collect(Collectors.toList());
    }
}

