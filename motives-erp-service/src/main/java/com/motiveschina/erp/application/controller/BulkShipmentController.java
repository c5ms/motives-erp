package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.model.command.BulkShipmentCreateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.query.BulkShipmentQuery;
import com.motiveschina.erp.application.service.BulkShipmentService;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentFilter;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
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
@Tag(name = "大货出运管理", description = "大货出运的管理接口")
@RequiredArgsConstructor
public class BulkShipmentController {

    private final BulkShipmentService bulkShipmentService;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final BulkShipmentRepository bulkShipmentRepository;

    @Operation(summary = "保存")
    @PostMapping("bulkShipment.save")
    public BulkShipmentDto save(@Valid @RequestBody BulkShipmentDto dto) {
        var shipment = bulkShipmentService.save(dto);
        return bulkShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bulkShipment.getById")
    public Optional<BulkShipmentDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkShipmentConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("bulkShipment.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkShipmentService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("bulkShipment.query")
    public PageResult<BulkShipmentDto> query(@ParameterObject BulkShipmentQuery query,
                                           @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var filter = BulkShipmentFilter.builder()
            .bulkOrderId(query.getBulkOrderId())
            .factoryId(query.getFactoryId())
            .shipmentDateFrom(query.getShipmentDateFrom())
            .shipmentDateTo(query.getShipmentDateTo())
            .no(query.getNo())
            .build();
        var result = bulkShipmentRepository.query(filter, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(bulkShipmentConverter::toDto);
    }

    @Operation(summary = "根据生产排产创建出货单")
    @PostMapping("bulkShipment.create")
    public BulkShipmentDto create(@Valid @RequestBody BulkShipmentCreateCommand command) {
        var shipment = bulkShipmentService.create(command);
        return bulkShipmentConverter.toDto(shipment);
    }
}
