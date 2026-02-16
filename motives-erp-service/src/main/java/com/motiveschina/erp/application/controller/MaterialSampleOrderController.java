package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialSampleOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderItemDto;
import com.motiveschina.erp.application.model.query.MaterialSampleOrderQuery;
import com.motiveschina.erp.application.service.MaterialSampleOrderService;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderRepository;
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
public class MaterialSampleOrderController {

    private final MaterialSampleOrderService materialSampleOrderService;
    private final MaterialSampleOrderConverter materialSampleOrderConverter;
    private final MaterialSampleOrderRepository materialSampleOrderRepository;

    @Operation(summary = "保存")
    @PostMapping("materialSampleOrder.save")
    public MaterialSampleOrderDto save(@Validated @RequestBody MaterialSampleOrderDto dto) {
        var order = materialSampleOrderService.save(dto);
        return materialSampleOrderRepository.findByIdWithItems(order.getId()).map(materialSampleOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialSampleOrder.getById")
    public Optional<MaterialSampleOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialSampleOrderRepository.findByIdWithItems(id).map(materialSampleOrderConverter::toDto);
    }

    @Operation(summary = "根据单号获取")
    @GetMapping("materialSampleOrder.getByNo")
    public Optional<MaterialSampleOrderDto> getByNo(@Parameter(description = "开发单号") @RequestParam OrderNo no) {
        return materialSampleOrderRepository.findByNo(no).flatMap(o -> materialSampleOrderRepository.findByIdWithItems(o.getId())).map(materialSampleOrderConverter::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialSampleOrder.query")
    public PageResult<MaterialSampleOrderDto> query(@ParameterObject MaterialSampleOrderQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialSampleOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialSampleOrderConverter::toSimpleDto);
    }

    @Operation(summary = "删除")
    @PostMapping("materialSampleOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialSampleOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("materialSampleOrder.submit")
    public MaterialSampleOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        materialSampleOrderService.submit(id);
        return materialSampleOrderRepository.findByIdWithItems(id).map(materialSampleOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "开始办理")
    @PostMapping("materialSampleOrder.start")
    public MaterialSampleOrderDto start(@Parameter(description = "ID") @RequestParam Long id) {
        materialSampleOrderService.start(id);
        return materialSampleOrderRepository.findByIdWithItems(id).map(materialSampleOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "完成办理")
    @PostMapping("materialSampleOrder.complete")
    public MaterialSampleOrderDto complete(@Parameter(description = "ID") @RequestParam Long id) {
        materialSampleOrderService.complete(id);
        return materialSampleOrderRepository.findByIdWithItems(id).map(materialSampleOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "保存明细")
    @PostMapping("materialSampleOrder.saveItems")
    public List<MaterialSampleOrderItemDto> saveItems(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @Validated @RequestBody List<MaterialSampleOrderItemDto> itemDtos) {
        var saved = materialSampleOrderService.saveItems(orderId, itemDtos);
        return saved.stream().map(materialSampleOrderConverter::toItemDto).toList();
    }

    @Operation(summary = "删除明细")
    @PostMapping("materialSampleOrder.deleteItems")
    public void deleteItems(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @RequestBody List<Long> itemIds) {
        materialSampleOrderService.deleteItems(orderId, itemIds);
    }
}
