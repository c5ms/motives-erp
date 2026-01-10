package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPreparationConverter;
import com.motiveschina.erp.application.model.dto.MaterialPreparationDto;
import com.motiveschina.erp.application.model.dto.MaterialPreparationItemDto;
import com.motiveschina.erp.application.model.query.MaterialPreparationQuery;
import com.motiveschina.erp.application.service.MaterialPreparationService;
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
public class MaterialPreparationController {

    private final MaterialPreparationService materialPreparationService;
    private final MaterialPreparationConverter materialPreparationConverter;

    @Operation(summary = "保存")
    @PostMapping("materialPreparation.save")
    public MaterialPreparationDto save(@Validated @RequestBody MaterialPreparationDto dto) {
        var preparation = materialPreparationService.save(dto);
        return materialPreparationConverter.toDto(preparation);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPreparation.getById")
    public Optional<MaterialPreparationDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPreparationConverter.toDto(id);
    }

    @Operation(summary = "根据单号获取")
    @GetMapping("materialPreparation.getByNo")
    public Optional<MaterialPreparationDto> getByNo(@Parameter(description = "备料单号") @RequestParam No no) {
        return materialPreparationConverter.toDtoByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPreparation.query")
    public PageResult<MaterialPreparationDto> query(@ParameterObject MaterialPreparationQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPreparationService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialPreparationConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("materialPreparation.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPreparationService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("materialPreparation.submit")
    public MaterialPreparationDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var preparation = materialPreparationService.submit(id);
        return materialPreparationConverter.toDto(preparation);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialPreparation.revoke")
    public MaterialPreparationDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var preparation = materialPreparationService.revoke(id);
        return materialPreparationConverter.toDto(preparation);
    }

    @Operation(summary = "保存明细")
    @PostMapping("materialPreparation.saveItem")
    public MaterialPreparationItemDto saveItem(@Parameter(description = "备料单ID") @RequestParam Long orderId,
                                               @Validated @RequestBody MaterialPreparationItemDto itemDto) {
        var item = materialPreparationService.saveItem(orderId, itemDto);
        return materialPreparationConverter.toItemDto(item);
    }

    @Operation(summary = "删除明细")
    @PostMapping("materialPreparation.deleteItem")
    public void deleteItem(@Parameter(description = "备料单ID") @RequestParam Long orderId,
                          @Parameter(description = "明细ID") @RequestParam Long itemId) {
        materialPreparationService.deleteItem(orderId, itemId);
    }
}


