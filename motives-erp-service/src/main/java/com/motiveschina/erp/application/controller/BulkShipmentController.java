package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.UpdateBulkShipmentCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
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

    @Operation(summary = "查询可出货的排产列表（已签合同且未完成）")
    @GetMapping("bulkShipment.listAvailableSchedules")
    public List<ProductionScheduleDto> listAvailableSchedules() {
        return bulkShipmentService.listAvailableSchedules();
    }

    @Operation(summary = "删除走货计划")
    @PostMapping("bulkShipment.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkShipmentService.delete(id);
    }

    @Operation(summary = "提交确认（草稿→已确认）")
    @PostMapping("bulkShipment.submit")
    public void submit(@Parameter(description = "ID") @RequestParam Long id) {
        bulkShipmentService.submit(id);
    }

    @Operation(summary = "撤销走货（已走货→草稿，无成本单；回滚排产已交货）")
    @PostMapping("bulkShipment.revoke")
    public void revoke(@Parameter(description = "ID") @RequestParam Long id) {
        bulkShipmentService.revoke(id);
    }

    @Operation(summary = "保存出货明细")
    @PostMapping("bulkShipment.saveItems")
    public List<BulkShipmentItemDto> saveItems(
            @Parameter(description = "出货单ID") @RequestParam Long shipmentId,
            @RequestBody List<BulkShipmentItemDto> items) {
        return bulkShipmentService.saveItems(shipmentId, items);
    }

    @Operation(summary = "更新走货计划包装报关信息")
    @PostMapping("bulkShipment.update")
    public BulkShipmentDto update(@RequestBody @Valid UpdateBulkShipmentCommand command) {
        return bulkShipmentService.update(command);
    }
}
