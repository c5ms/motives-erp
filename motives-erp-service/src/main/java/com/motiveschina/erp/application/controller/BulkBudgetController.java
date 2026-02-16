package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkBudgetConverter;
import com.motiveschina.erp.application.converter.BulkBudgetItemConverter;
import com.motiveschina.erp.application.converter.BulkBudgetMaterialConverter;
import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkBudgetDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetItemDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.query.BulkBudgetQuery;
import com.motiveschina.erp.application.service.BulkBudgetService;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetRepository;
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

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "大货预算管理", description = "大货预算的管理接口")
@RequiredArgsConstructor
public class BulkBudgetController {

    private final BulkBudgetService bulkBudgetService;
    private final BulkBudgetConverter bulkBudgetConverter;
    private final BulkBudgetMaterialConverter bulkBudgetMaterialConverter;
    private final BulkBudgetItemConverter bulkBudgetItemConverter;
    private final BulkOrderConverter bulkOrderConverter;
    private final BulkBudgetRepository bulkBudgetRepository;

    @Operation(summary = "保存")
    @PostMapping("bulkBudget.save")
    public BulkBudgetDto save(@Valid @RequestBody BulkBudgetDto dto) {
        var budget = bulkBudgetService.save(dto);
        return bulkBudgetConverter.toDto(budget);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bulkBudget.getById")
    public Optional<BulkBudgetDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkBudgetRepository.findById(id).map(bulkBudgetConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("bulkBudget.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkBudgetService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("bulkBudget.query")
    public PageResult<BulkBudgetDto> query(@ParameterObject BulkBudgetQuery query,
                                           @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = bulkBudgetService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(bulkBudgetConverter::toSimpleDto);
    }

    @Operation(summary = "提交")
    @PostMapping("bulkBudget.submit")
    public BulkBudgetDto submit(@Parameter(description = "预算ID") @RequestParam Long id) {
        var budget = bulkBudgetService.submit(id);
        return bulkBudgetConverter.toDto(budget);
    }

    @Operation(summary = "撤销")
    @PostMapping("bulkBudget.revoke")
    public BulkBudgetDto revoke(@Parameter(description = "预算ID") @RequestParam Long id) {
        var budget = bulkBudgetService.revoke(id);
        return bulkBudgetConverter.toDto(budget);
    }

    @Operation(summary = "保存订单预算")
    @PostMapping("bulkBudget.saveBudgets")
    public void saveBudgets(@Parameter(description = "预算ID") @RequestParam Long budgetId,
                            @Valid @RequestBody List<BudgetSaveCommand> commands) {
        bulkBudgetService.saveBudgets(budgetId, commands);
    }

    @Operation(summary = "添加订单")
    @PostMapping("bulkBudget.addOrders")
    public BulkBudgetDto addOrders(@Parameter(description = "预算ID") @RequestParam Long budgetId,
                                   @RequestBody List<Long> orderIds) {
        var budget = bulkBudgetService.addOrders(budgetId, orderIds);
        return bulkBudgetConverter.toDto(budget);
    }

    @Operation(summary = "移除订单")
    @PostMapping("bulkBudget.removeOrders")
    public BulkBudgetDto removeOrders(@Parameter(description = "预算ID") @RequestParam Long budgetId,
                                      @RequestBody List<Long> orderIds) {
        var budget = bulkBudgetService.removeOrders(budgetId, orderIds);
        return bulkBudgetConverter.toDto(budget);
    }

    @Operation(summary = "列出可用订单")
    @GetMapping("bulkBudget.listAvailableOrders")
    public List<BulkOrderDto> listAvailableOrders(@Parameter(description = "预算ID") @RequestParam Long budgetId) {
        return bulkBudgetService.listAvailableOrders(budgetId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "列出已绑定订单")
    @GetMapping("bulkBudget.listBoundOrders")
    public List<BulkOrderDto> listBoundOrders(@Parameter(description = "预算ID") @RequestParam Long budgetId) {
        return bulkBudgetService.listBoundOrders(budgetId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "保存物料")
    @PostMapping("bulkBudget.saveMaterials")
    public List<BulkBudgetMaterialDto> saveMaterials(@Parameter(description = "预算ID") @RequestParam Long budgetId,
                                                     @Valid @RequestBody List<BulkBudgetMaterialDto> materialDtos) {
        return bulkBudgetService.saveMaterials(budgetId, materialDtos)
            .stream()
            .map(bulkBudgetMaterialConverter::toDto)
            .toList();
    }

    @Operation(summary = "删除物料")
    @PostMapping("bulkBudget.deleteMaterials")
    public void deleteMaterials(@RequestBody List<Long> materialIds) {
        bulkBudgetService.deleteMaterials(materialIds);
    }

    @Operation(summary = "列出预算明细")
    @GetMapping("bulkBudget.listBudgetItems")
    public List<BulkBudgetItemDto> listBudgetItems(@Parameter(description = "预算ID") @RequestParam Long budgetId) {
        return bulkBudgetService.listBudgetItems(budgetId)
            .stream()
            .map(bulkBudgetItemConverter::toDto)
            .toList();
    }

    @Operation(summary = "从BOM导入物料预算")
    @PostMapping("bulkBudget.importFromBom")
    public List<BulkBudgetMaterialDto> importFromBom(@Parameter(description = "预算ID") @RequestParam Long budgetId) {
        return bulkBudgetService.importFromBom(budgetId)
            .stream()
            .map(bulkBudgetMaterialConverter::toDto)
            .toList();
    }
}

