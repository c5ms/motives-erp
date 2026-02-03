package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.FactoryMaterialRemainConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.BulkShipmentCreateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainDto;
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
import java.util.stream.Collectors;

@RestController
@Tag(name = "大货出运管理", description = "大货出运的管理接口")
@RequiredArgsConstructor
public class BulkShipmentController {

    private final BulkShipmentService bulkShipmentService;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ProductionScheduleConverter productionScheduleConverter;
    private final FactoryMaterialRemainConverter factoryMaterialRemainConverter;

    @Operation(summary = "创建大货出运单")
    @PostMapping("bulkShipment.create")
    public BulkShipmentDto create(@Valid @RequestBody BulkShipmentCreateCommand command) {
        var shipment = bulkShipmentService.create(command);
        return bulkShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "保存大货出运单基本信息")
    @PostMapping("bulkShipment.save")
    public BulkShipmentDto save(@Valid @RequestBody BulkShipmentDto dto) {
        var shipment = bulkShipmentService.save(dto);
        return bulkShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "根据ID获取大货出运单")
    @GetMapping("bulkShipment.getById")
    public Optional<BulkShipmentDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkShipmentConverter.toDto(id);
    }

    @Operation(summary = "分页查询大货出运单")
    @GetMapping("bulkShipment.query")
    public PageResult<BulkShipmentDto> query(@ParameterObject BulkShipmentQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = bulkShipmentService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements())
            .map(bulkShipmentConverter::toDto);
    }

    @Operation(summary = "提交大货出运单")
    @PostMapping("bulkShipment.submit")
    public BulkShipmentDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var shipment = bulkShipmentService.submit(id);
        return bulkShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "撤销大货出运单")
    @PostMapping("bulkShipment.revoke")
    public BulkShipmentDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var shipment = bulkShipmentService.revoke(id);
        return bulkShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "查询可添加的排产")
    @GetMapping("bulkShipment.listAvailableSchedules")
    public List<ProductionScheduleDto> listAvailableSchedules(@Parameter(description = "出运单ID") @RequestParam Long shipmentId) {
        var list = bulkShipmentService.listAvailableSchedules(shipmentId);
        return list.stream().map(productionScheduleConverter::toDto).collect(Collectors.toList());
    }

    @Operation(summary = "添加排产到出运单")
    @PostMapping("bulkShipment.addSchedules")
    public BulkShipmentDto addSchedules(@Parameter(description = "出运单ID") @RequestParam Long shipmentId,
                                        @RequestBody List<Long> scheduleIds) {
        var shipment = bulkShipmentService.addProductionSchedules(shipmentId, scheduleIds);
        return bulkShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "从出运单移除排产")
    @PostMapping("bulkShipment.removeSchedules")
    public BulkShipmentDto removeSchedules(@Parameter(description = "出运单ID") @RequestParam Long shipmentId,
                                           @RequestBody List<Long> scheduleIds) {
        var shipment = bulkShipmentService.removeProductionSchedules(shipmentId, scheduleIds);
        return bulkShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "批量更新出运明细")
    @PostMapping("bulkShipment.updateItems")
    public BulkShipmentDto updateItems(@Parameter(description = "出运单ID") @RequestParam Long shipmentId,
                                       @Valid @RequestBody List<BulkShipmentItemDto> itemDtos) {
        var shipment = bulkShipmentService.updateItems(shipmentId, itemDtos);
        return bulkShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "删除大货出运单")
    @PostMapping("bulkShipment.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkShipmentService.delete(id);
    }

    @Operation(summary = "从出运单创建生产核料单（按工厂+款号分组）")
    @PostMapping("bulkShipment.createMaterialRemains")
    public List<FactoryMaterialRemainDto> createMaterialRemains(@Parameter(description = "出运单ID") @RequestParam Long shipmentId) {
        var remains = bulkShipmentService.createMaterialRemains(shipmentId);
        return remains.stream().map(factoryMaterialRemainConverter::toDto).toList();
    }
}
