package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialDevOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRecordDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.application.model.query.MaterialDevOrderQuery;
import com.motiveschina.erp.application.service.MaterialDevOrderService;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrderRepository;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "物料开发单", description = "物料开发单的增删改查与状态流转")
@RequiredArgsConstructor
public class MaterialDevOrderController {

    private final MaterialDevOrderService materialDevOrderService;
    private final MaterialDevOrderConverter materialDevOrderConverter;
    private final MaterialDevOrderRepository materialDevOrderRepository;

    @Operation(summary = "保存")
    @PostMapping("materialDevOrder.save")
    public MaterialDevOrderDto save(@Validated @RequestBody MaterialDevOrderDto dto) {
        var order = materialDevOrderService.save(dto);
        return materialDevOrderRepository.findByIdWithRequirements(order.getId()).map(materialDevOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialDevOrder.getById")
    public Optional<MaterialDevOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDevOrderRepository.findByIdWithRequirements(id).map(materialDevOrderConverter::toDto);
    }

    @Operation(summary = "根据单号获取")
    @GetMapping("materialDevOrder.getByNo")
    public Optional<MaterialDevOrderDto> getByNo(@Parameter(description = "开发单号") @RequestParam OrderNo no) {
        return materialDevOrderRepository.findByNo(no).flatMap(o -> materialDevOrderRepository.findByIdWithRequirements(o.getId())).map(materialDevOrderConverter::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialDevOrder.query")
    public PageResult<MaterialDevOrderDto> query(@ParameterObject MaterialDevOrderQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialDevOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialDevOrderConverter::toSimpleDto);
    }

    @Operation(summary = "删除")
    @PostMapping("materialDevOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialDevOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("materialDevOrder.submit")
    public MaterialDevOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        materialDevOrderService.submit(id);
        return materialDevOrderRepository.findByIdWithRequirements(id).map(materialDevOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "开始办理")
    @PostMapping("materialDevOrder.start")
    public MaterialDevOrderDto start(@Parameter(description = "ID") @RequestParam Long id) {
        materialDevOrderService.start(id);
        return materialDevOrderRepository.findByIdWithRequirements(id).map(materialDevOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "完成办理")
    @PostMapping("materialDevOrder.complete")
    public MaterialDevOrderDto complete(@Parameter(description = "ID") @RequestParam Long id) {
        materialDevOrderService.complete(id);
        return materialDevOrderRepository.findByIdWithRequirements(id).map(materialDevOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "保存开发需求")
    @PostMapping("materialDevOrder.saveRequirements")
    public List<MaterialDevRequirementDto> saveRequirements(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @Validated @RequestBody List<MaterialDevRequirementDto> requirementDtos) {
        var saved = materialDevOrderService.saveRequirements(orderId, requirementDtos);
        return saved.stream().map(materialDevOrderConverter::toRequirementDto).toList();
    }

    @Operation(summary = "删除开发需求")
    @PostMapping("materialDevOrder.deleteRequirements")
    public void deleteRequirements(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @RequestBody List<Long> requirementIds) {
        materialDevOrderService.deleteRequirements(orderId, requirementIds);
    }

    @Operation(summary = "保存采购记录")
    @PostMapping("materialDevOrder.saveRecords")
    public List<MaterialDevRecordDto> saveRecords(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @Validated @RequestBody List<MaterialDevRecordDto> recordDtos) {
        var saved = materialDevOrderService.saveRecords(orderId, recordDtos);
        return saved.stream().map(materialDevOrderConverter::toRecordDto).toList();
    }

    @Operation(summary = "删除采购记录")
    @PostMapping("materialDevOrder.deleteRecords")
    public void deleteRecords(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @RequestBody List<Long> recordIds) {
        materialDevOrderService.deleteRecords(orderId, recordIds);
    }
}
