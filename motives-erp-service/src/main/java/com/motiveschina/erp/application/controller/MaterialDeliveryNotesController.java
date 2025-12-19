package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialDeliveryNotesConverter;
import com.motiveschina.erp.application.model.dto.MaterialDeliveryNotesDto;
import com.motiveschina.erp.application.model.query.MaterialDeliveryNotesQuery;
import com.motiveschina.erp.application.service.MaterialDeliveryNotesService;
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
@Tag(name = "送货通知单管理", description = "送货通知单的管理接口")
@RequiredArgsConstructor
public class MaterialDeliveryNotesController {

    private final MaterialDeliveryNotesService materialDeliveryNotesService;
    private final MaterialDeliveryNotesConverter materialDeliveryNotesConverter;

    @Operation(summary = "保存")
    @PostMapping("materialDeliveryNotes.save")
    public MaterialDeliveryNotesDto save(@Valid @RequestBody MaterialDeliveryNotesDto dto) {
        var notes = materialDeliveryNotesService.save(dto);
        return materialDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialDeliveryNotes.getById")
    public Optional<MaterialDeliveryNotesDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDeliveryNotesConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("materialDeliveryNotes.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialDeliveryNotesService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialDeliveryNotes.query")
    public PageResult<MaterialDeliveryNotesDto> query(@ParameterObject MaterialDeliveryNotesQuery query,
                                                       @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialDeliveryNotesService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialDeliveryNotesConverter::toDto);
    }

    @Operation(summary = "提交")
    @PostMapping("materialDeliveryNotes.submit")
    public MaterialDeliveryNotesDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var notes = materialDeliveryNotesService.submit(id);
        return materialDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "标记已发出")
    @PostMapping("materialDeliveryNotes.markSent")
    public MaterialDeliveryNotesDto markSent(@Parameter(description = "ID") @RequestParam Long id) {
        var notes = materialDeliveryNotesService.markSent(id);
        return materialDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "标记已收货")
    @PostMapping("materialDeliveryNotes.markReceived")
    public MaterialDeliveryNotesDto markReceived(@Parameter(description = "ID") @RequestParam Long id) {
        var notes = materialDeliveryNotesService.markReceived(id);
        return materialDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "作废")
    @PostMapping("materialDeliveryNotes.cancel")
    public MaterialDeliveryNotesDto cancel(@Parameter(description = "ID") @RequestParam Long id) {
        var notes = materialDeliveryNotesService.cancel(id);
        return materialDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "根据采购单ID查询列表")
    @GetMapping("materialDeliveryNotes.listByOrderId")
    public List<MaterialDeliveryNotesDto> listByOrderId(@Parameter(description = "采购单ID") @RequestParam Long orderId) {
        var notes = materialDeliveryNotesService.listByOrderId(orderId);
        return notes.stream().map(materialDeliveryNotesConverter::toDto).toList();
    }
}

