package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.PurchaseDeliveryNotesConverter;
import com.motiveschina.erp.application.model.dto.PurchaseDeliveryNotesDto;
import com.motiveschina.erp.application.service.PurchaseDeliveryNotesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@Tag(name = "采购合同送货通知单管理", description = "采购合同送货通知单的管理接口")
@RequiredArgsConstructor
public class PurchaseDeliveryNotesController {

    private final PurchaseDeliveryNotesService purchaseDeliveryNotesService;
    private final PurchaseDeliveryNotesConverter purchaseDeliveryNotesConverter;

    @Operation(summary = "保存")
    @PostMapping("purchaseDeliveryNotes.save")
    public PurchaseDeliveryNotesDto save(@Valid @RequestBody PurchaseDeliveryNotesDto dto) {
        var notes = purchaseDeliveryNotesService.save(dto);
        return purchaseDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseDeliveryNotes.getById")
    public Optional<PurchaseDeliveryNotesDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseDeliveryNotesConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("purchaseDeliveryNotes.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        purchaseDeliveryNotesService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("purchaseDeliveryNotes.submit")
    public PurchaseDeliveryNotesDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var notes = purchaseDeliveryNotesService.submit(id);
        return purchaseDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "标记已发出")
    @PostMapping("purchaseDeliveryNotes.markSent")
    public PurchaseDeliveryNotesDto markSent(@Parameter(description = "ID") @RequestParam Long id) {
        var notes = purchaseDeliveryNotesService.markSent(id);
        return purchaseDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "标记已收货")
    @PostMapping("purchaseDeliveryNotes.markReceived")
    public PurchaseDeliveryNotesDto markReceived(@Parameter(description = "ID") @RequestParam Long id) {
        var notes = purchaseDeliveryNotesService.markReceived(id);
        return purchaseDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "作废")
    @PostMapping("purchaseDeliveryNotes.cancel")
    public PurchaseDeliveryNotesDto cancel(@Parameter(description = "ID") @RequestParam Long id) {
        var notes = purchaseDeliveryNotesService.cancel(id);
        return purchaseDeliveryNotesConverter.toDto(notes);
    }

    @Operation(summary = "根据采购合同ID查询列表")
    @GetMapping("purchaseDeliveryNotes.listByContractId")
    public List<PurchaseDeliveryNotesDto> listByContractId(@Parameter(description = "采购合同ID") @RequestParam Long contractId) {
        var notes = purchaseDeliveryNotesService.listByContractId(contractId);
        return notes.stream().map(purchaseDeliveryNotesConverter::toDto).collect(Collectors.toList());
    }
}

