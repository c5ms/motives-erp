package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.PurchaseShipmentConverter;
import com.motiveschina.erp.application.model.dto.PurchaseShipmentDto;
import com.motiveschina.erp.application.service.PurchaseShipmentService;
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
@Tag(name = "采购送货单管理", description = "采购送货单的管理接口")
@RequiredArgsConstructor
public class PurchaseShipmentController {

    private final PurchaseShipmentService purchaseShipmentService;
    private final PurchaseShipmentConverter purchaseShipmentConverter;

    @Operation(summary = "根据合同ID查询送货单列表")
    @GetMapping("purchaseShipment.listByContractId")
    public List<PurchaseShipmentDto> listByContractId(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        var shipments = purchaseShipmentService.listByContractId(contractId);
        return shipments.stream()
            .map(purchaseShipmentConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseShipment.getById")
    public Optional<PurchaseShipmentDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseShipmentConverter.toDto(id);
    }

    @Operation(summary = "保存")
    @PostMapping("purchaseShipment.save")
    public PurchaseShipmentDto save(@Valid @RequestBody PurchaseShipmentDto dto) {
        var shipment = purchaseShipmentService.save(dto);
        return purchaseShipmentConverter.toDto(shipment);
    }

    @Operation(summary = "删除")
    @PostMapping("purchaseShipment.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        purchaseShipmentService.delete(id);
    }
}

