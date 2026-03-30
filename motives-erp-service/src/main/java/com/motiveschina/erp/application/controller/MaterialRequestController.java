package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.query.MaterialRequestQuery;
import com.motiveschina.erp.application.service.MaterialRequestService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "物料需求管理", description = "物料需求的管理接口")
@RequiredArgsConstructor
public class MaterialRequestController {

    private final MaterialRequestService materialRequestService;

    @Operation(summary = "根据ID获取")
    @GetMapping("materialRequest.getById")
    public Optional<MaterialRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialRequestService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialRequest.query")
    public PageResult<MaterialRequestDto> query(@ParameterObject MaterialRequestQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "完成采购")
    @PostMapping("materialRequest.completePurchase")
    public MaterialRequestDto completePurchase(@Parameter(description = "物料采购计划ID") @RequestParam Long planId) {
        return materialRequestService.completePurchase(planId);
    }

    @Operation(summary = "继续采购")
    @PostMapping("materialRequest.pendingPurchase")
    public MaterialRequestDto pendingPurchase(@Parameter(description = "物料采购计划 ID") @RequestParam Long planId) {
        return materialRequestService.pendingPurchase(planId);
    }

    @Operation(summary = "查询可收料工厂列表", description = "根据物料需求 ID 查询大货订单关联的排产工厂列表")
    @GetMapping("materialRequest.getReceiveFactories")
    public List<FactoryDto> getReceiveFactories(@Parameter(description = "物料需求 ID") @RequestParam Long id) {
        return materialRequestService.getReceiveFactories(id);

}

}
