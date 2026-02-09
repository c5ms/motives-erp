package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPrepOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialPrepOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPrepOrderItemDto;
import com.motiveschina.erp.application.model.query.MaterialPrepOrderQuery;
import com.motiveschina.erp.application.service.MaterialPrepOrderService;
import com.motiveschina.erp.domain.shared.no.No;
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

import java.util.Optional;

@RestController
@Tag(name = "备料单管理")
@RequiredArgsConstructor
public class MaterialPrepOrderController {

    private final MaterialPrepOrderService materialPrepOrderService;
    private final MaterialPrepOrderConverter materialPrepOrderConverter;

    @Operation(summary = "保存")
    @PostMapping("materialPrepOrder.save")
    public MaterialPrepOrderDto save(@Validated @RequestBody MaterialPrepOrderDto dto) {
        var preparation = materialPrepOrderService.save(dto);
        return materialPrepOrderConverter.toDto(preparation);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPrepOrder.getById")
    public Optional<MaterialPrepOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPrepOrderConverter.toDto(id);
    }

    @Operation(summary = "根据单号获取")
    @GetMapping("materialPrepOrder.getByNo")
    public Optional<MaterialPrepOrderDto> getByNo(@Parameter(description = "备料单号") @RequestParam No no) {
        return materialPrepOrderConverter.toDtoByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPrepOrder.query")
    public PageResult<MaterialPrepOrderDto> query(@ParameterObject MaterialPrepOrderQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPrepOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialPrepOrderConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("materialPrepOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPrepOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("materialPrepOrder.submit")
    public MaterialPrepOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var preparation = materialPrepOrderService.submit(id);
        return materialPrepOrderConverter.toDto(preparation);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialPrepOrder.revoke")
    public MaterialPrepOrderDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var preparation = materialPrepOrderService.revoke(id);
        return materialPrepOrderConverter.toDto(preparation);
    }

    @Operation(summary = "保存明细")
    @PostMapping("materialPrepOrder.saveItem")
    public MaterialPrepOrderItemDto saveItem(@Parameter(description = "备料单ID") @RequestParam Long orderId,
                                             @Validated @RequestBody MaterialPrepOrderItemDto itemDto) {
        var item = materialPrepOrderService.saveItem(orderId, itemDto);
        return materialPrepOrderConverter.toItemDto(item);
    }

    @Operation(summary = "删除明细")
    @PostMapping("materialPrepOrder.deleteItem")
    public void deleteItem(@Parameter(description = "备料单ID") @RequestParam Long orderId,
                           @Parameter(description = "明细ID") @RequestParam Long itemId) {
        materialPrepOrderService.deleteItem(orderId, itemId);
    }
}


