package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.PurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.PurchaseScheduleQuery;
import com.motiveschina.erp.application.service.PurchaseScheduleService;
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

@RestController
@Tag(name = "物料采购计划管理", description = "物料采购计划的管理接口")
@RequiredArgsConstructor
public class PurchaseScheduleController {

    private final PurchaseScheduleService purchaseScheduleService;

    @Operation(summary = "分页查询")
    @GetMapping("purchaseSchedule.query")
    public PageResult<PurchaseScheduleDto> query(@ParameterObject PurchaseScheduleQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = purchaseScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存满足计划")
    @PostMapping("purchaseSchedule.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public PurchaseScheduleDto saveSchedule(@Parameter(description = "物料需求ID") @RequestParam Long planId,
                                            @Valid @RequestBody PurchaseScheduleDto dto) {
        return purchaseScheduleService.save(planId, dto);
    }

    @Operation(summary = "删除满足计划")
    @PostMapping("purchaseSchedule.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "采购计划ID") @RequestParam Long id) {
        purchaseScheduleService.deleteSchedule(id);
    }

    @Operation(summary = "根据物料需求ID查询采购计划列表")
    @GetMapping("purchaseSchedule.listByPlanId")
    public List<PurchaseScheduleDto> listByPlanId(@Parameter(description = "物料需求ID") @RequestParam Long planId) {
        return purchaseScheduleService.listByPlanId(planId);
    }

}
