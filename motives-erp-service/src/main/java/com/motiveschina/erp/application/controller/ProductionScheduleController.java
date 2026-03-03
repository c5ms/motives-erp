package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.UpdateScheduleProductionInfoCommand;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionScheduleQuery;
import com.motiveschina.erp.application.service.ProductionScheduleService;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "生产计划管理", description = "生产计划的管理接口")
@RequiredArgsConstructor
public class ProductionScheduleController {

    private final ProductionScheduleService productionScheduleService;

    @Operation(summary = "分页查询")
    @GetMapping("productionSchedule.query")
    public PageResult<ProductionScheduleDto> query(@ParameterObject ProductionScheduleQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }


    @Operation(summary = "保存排产记录")
    @PostMapping("productionSchedule.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto saveSchedule(@Parameter(description = "大货订单 ID") @RequestParam Long bulkOrderId,
                                              @Valid @RequestBody ProductionScheduleDto dto) {
        return productionScheduleService.saveSchedule(bulkOrderId, dto);
    }

    @Operation(summary = "删除排产记录")
    @PostMapping("productionSchedule.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        productionScheduleService.deleteSchedule(id);
    }

    @Operation(summary = "根据大货订单 ID 查询排产列表")
    @GetMapping("productionSchedule.listByBulkOrderId")
    public List<ProductionScheduleDto> listByBulkOrderId(@Parameter(description = "大货订单 ID") @RequestParam Long bulkOrderId) {
        return productionScheduleService.listByBulkOrderId(bulkOrderId);
    }

    @Operation(summary = "根据ID获取排产记录")
    @GetMapping("productionSchedule.getById")
    public Optional<ProductionScheduleDto> getById(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        return productionScheduleService.getById(id);
    }

    @Operation(summary = "更新排产生产信息")
    @PostMapping("productionSchedule.updateScheduleProductionInfo")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto updateScheduleProductionInfo(@Parameter(description = "排产记录ID") @RequestParam Long id,
                                                              @Valid @RequestBody UpdateScheduleProductionInfoCommand command) {
        return productionScheduleService.updateScheduleProductionInfo(id, command);
    }

    @Operation(summary = "完成生产")
    @PostMapping("productionSchedule.completeProduction")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto completeProduction(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        return productionScheduleService.completeProduction(id);
    }

    @Operation(summary = "继续生产")
    @PostMapping("productionSchedule.pendingProduction")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto pendingProduction(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        return productionScheduleService.pendingProduction(id);
    }

}
