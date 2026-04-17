package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.UpdateScheduleProductionInfoCommand;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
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
                                                   @ParameterObject @PageableDefault(sort = "bulkOrder.no", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }


    @Operation(summary = "保存排产记录")
    @PostMapping("productionSchedule.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto saveSchedule(@Valid @RequestBody ProductionScheduleDto dto) {
        return productionScheduleService.saveSchedule(dto);
    }

    @Operation(summary = "根据 ID 获取排产记录")
    @GetMapping("productionSchedule.getById")
    public Optional<ProductionScheduleDto> getById(@Parameter(description = "排产记录 ID") @RequestParam Long id) {
        return productionScheduleService.getById(id);
    }

    @Operation(summary = "更新排产生产信息")
    @PostMapping("productionSchedule.updateScheduleProductionInfo")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto updateScheduleProductionInfo(@Parameter(description = "排产记录 ID") @RequestParam Long id,
                                                              @Valid @RequestBody UpdateScheduleProductionInfoCommand command) {
        return productionScheduleService.updateScheduleProductionInfo(id, command);
    }

    @Operation(summary = "取消排产安排", description = "清空排产的工厂、交期、金额等信息，使订单回到未排产状态")
    @PostMapping("productionSchedule.cancelSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto cancelSchedule(@Parameter(description = "排产记录 ID") @RequestParam Long id) {
        return productionScheduleService.cancelSchedule(id);
    }

    @Operation(summary = "删除排产", description = "物理删除排产记录。仅 DRAFT 或 EFFECTIVE 状态可删除，禁止删除订单的最后一个排产")
    @PostMapping("productionSchedule.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "排产记录 ID") @RequestParam Long id) {
        productionScheduleService.deleteSchedule(id);
    }

    @Operation(summary = "根据大货订单 ID 查询所有排产")
    @GetMapping("productionSchedule.listByBulkOrderId")
    public List<ProductionScheduleDto> listByBulkOrderId(@Parameter(description = "大货订单 ID") @RequestParam Long bulkOrderId) {
        return productionScheduleService.listByBulkOrderId(bulkOrderId);
    }

    @Operation(summary = "创建空白排产", description = "拆分排产：创建空白排产，用户后续通过编辑按钮填写排产信息")
    @PostMapping("productionSchedule.createEmptySchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto createEmptySchedule(@Parameter(description = "原排产记录 ID") @RequestParam Long id) {
        return productionScheduleService.createEmptySchedule(id);
    }

    @Operation(summary = "提交排产", description = "将排产状态从 DRAFT 变为 EFFECTIVE，提交后禁止拆分")
    @PostMapping("productionSchedule.submit")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto submit(@Parameter(description = "排产记录 ID") @RequestParam Long id) {
        return productionScheduleService.submit(id);
    }

    @Operation(summary = "查询排产物料需求")
    @GetMapping("productionSchedule.listMaterialRequests")
    public List<ProductionMaterialRequestDto> listMaterialRequests(@Parameter(description = "排产 ID") @RequestParam Long scheduleId) {
        return productionScheduleService.listMaterialRequests(scheduleId);
    }

}
