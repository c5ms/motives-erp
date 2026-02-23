package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.BizDictBatchImportCommand;
import com.motiveschina.erp.application.model.dto.BizDictDto;
import com.motiveschina.erp.application.service.BizDictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "业务字典管理", description = "业务字典的管理接口")
@RequiredArgsConstructor
public class BizDictController {

    private final BizDictService bizDictService;

    @Operation(summary = "保存")
    @PostMapping("bizDict.save")
    public BizDictDto save(@Valid @RequestBody BizDictDto dto) {
        return bizDictService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bizDict.getById")
    public Optional<BizDictDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bizDictService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("bizDict.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bizDictService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("bizDict.submit")
    public BizDictDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return bizDictService.submit(id);
    }

    @Operation(summary = "启用")
    @PostMapping("bizDict.enable")
    public BizDictDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return bizDictService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("bizDict.disable")
    public BizDictDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return bizDictService.disable(id);
    }

    @Operation(summary = "根据字典编码查询")
    @GetMapping("bizDict.listByDictionary")
    public List<BizDictDto> listByDictionary(@Parameter(description = "字典编码") @RequestParam String dictionary) {
        return bizDictService.listByDictionary(dictionary);
    }


    @Operation(summary = "列出所有字典")
    @GetMapping("bizDict.listAll")
    public List<BizDictDto> listAll() {
        return bizDictService.listAll();
    }

    @Operation(summary = "批量导入")
    @PostMapping("bizDict.batchImport")
    public List<BizDictDto> batchImport(@Valid @RequestBody BizDictBatchImportCommand command) {
        return bizDictService.batchImport(command);
    }
}
