package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.BulkShipmentQuery;
import com.motiveschina.erp.application.service.BulkShipmentService;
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
@Tag(name = "走货计划管理", description = "走货计划的管理接口")
@RequiredArgsConstructor
public class BulkShipmentController {

    private final BulkShipmentService bulkShipmentService;

    @Operation(summary = "保存走货计划")
    @PostMapping("bulkShipment.save")
    public BulkShipmentDto save(@Valid @RequestBody BulkShipmentDto dto) {
        return bulkShipmentService.save(dto);
    }

    @Operation(summary = "根据ID获取走货计划")
    @GetMapping("bulkShipment.getById")
    public Optional<BulkShipmentDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkShipmentService.getById(id);
    }

    @Operation(summary = "分页查询走货计划")
    @GetMapping("bulkShipment.query")
    public PageResult<BulkShipmentDto> query(@ParameterObject BulkShipmentQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = bulkShipmentService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "查询所有未出运排产（用于左侧树）")
    @GetMapping("bulkShipment.listAllSchedulesForTree")
    public List<ProductionScheduleDto> listAllSchedulesForTree() {
        return bulkShipmentService.listAllSchedulesForTree();
    }

    @Operation(summary = "查询可用于创建走货计划的排产列表（可选按客户过滤）")
    @GetMapping("bulkShipment.listSchedulesForCreate")
    public List<ProductionScheduleDto> listSchedulesForCreate(@Parameter(description = "客户ID，必填") @RequestParam(required = false) Long customerId) {
        return bulkShipmentService.listSchedulesForCreate(customerId);
    }

    @Operation(summary = "删除走货计划")
    @PostMapping("bulkShipment.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkShipmentService.delete(id);
    }
}
