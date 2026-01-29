package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialTransferConverter;
import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.application.service.MaterialTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "物料调拨管理", description = "物料调拨的管理接口")
@RequiredArgsConstructor
public class MaterialTransferController {

    private final MaterialTransferService materialTransferService;
    private final MaterialTransferConverter materialTransferConverter;

    @Operation(summary = "根据物料需求计划ID查询调拨列表")
    @GetMapping("materialTransfer.listByPlanId")
    public List<MaterialTransferDto> listByPlanId(@Parameter(description = "物料需求计划ID") @RequestParam Long planId) {
        var transfers = materialTransferService.listByPlanId(planId);
        return transfers.stream().map(materialTransferConverter::toDto).toList();
    }

    @Operation(summary = "保存调拨计划")
    @PostMapping("materialTransfer.saveTransfer")
    @Transactional(rollbackFor = Exception.class)
    public MaterialTransferDto saveTransfer(@Parameter(description = "物料需求计划ID") @RequestParam Long planId,
                                           @Valid @RequestBody MaterialTransferDto dto) {
        var transfer = materialTransferService.saveTransfer(planId, dto);
        return materialTransferConverter.toDto(transfer);
    }

    @Operation(summary = "删除调拨计划")
    @PostMapping("materialTransfer.deleteTransfer")
    @Transactional(rollbackFor = Exception.class)
    public void deleteTransfer(@Parameter(description = "调拨计划ID") @RequestParam Long id) {
        materialTransferService.deleteTransfer(id);
    }

}
