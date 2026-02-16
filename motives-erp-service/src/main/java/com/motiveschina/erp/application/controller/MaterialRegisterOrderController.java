package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialRegisterOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderDto;
import com.motiveschina.erp.application.model.query.MaterialRegisterOrderQuery;
import com.motiveschina.erp.application.service.MaterialRegisterOrderService;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderRepository;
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
@Tag(name = "物料登记单", description = "物料登记申请管理")
@RequiredArgsConstructor
public class MaterialRegisterOrderController {

    private final MaterialRegisterOrderService materialRegisterOrderService;
    private final MaterialRegisterOrderConverter materialRegisterOrderConverter;
    private final MaterialRegisterOrderRepository materialRegisterOrderRepository;

    @Operation(summary = "保存")
    @PostMapping("materialRegisterOrder.save")
    public MaterialRegisterOrderDto save(@Valid @RequestBody MaterialRegisterOrderDto dto) {
        var order = materialRegisterOrderService.save(dto);
        return materialRegisterOrderConverter.toDto(order);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialRegisterOrder.getById")
    public Optional<MaterialRegisterOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialRegisterOrderRepository.findByIdWithItems(id).map(materialRegisterOrderConverter::toDto);
    }

    @Operation(summary = "提交")
    @PostMapping("materialRegisterOrder.submit")
    public MaterialRegisterOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        materialRegisterOrderService.submit(id);
        return materialRegisterOrderRepository.findByIdWithItems(id).map(materialRegisterOrderConverter::toDto).orElseThrow();
    }

    @Operation(summary = "删除")
    @PostMapping("materialRegisterOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialRegisterOrderService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialRegisterOrder.query")
    public PageResult<MaterialRegisterOrderDto> query(@ParameterObject MaterialRegisterOrderQuery query,
                                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialRegisterOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialRegisterOrderConverter::toSimpleDto);
    }
}
