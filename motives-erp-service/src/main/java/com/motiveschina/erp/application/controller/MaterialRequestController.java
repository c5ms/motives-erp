package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.FactoryConverter;
import com.motiveschina.erp.application.converter.MaterialRequestConverter;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.query.MaterialRequestQuery;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.service.MaterialRequestService;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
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
import java.util.stream.Collectors;

@RestController
@Tag(name = "物料需求管理", description = "物料需求的管理接口")
@RequiredArgsConstructor
public class MaterialRequestController {

    private final FactoryConverter factoryConverter;
    private final MaterialRequestConverter materialRequestConverter;
    private final MaterialRequestService materialRequestService;
    private final MaterialRequestRepository materialRequestRepository;

    @Operation(summary = "根据ID获取")
    @GetMapping("materialRequest.getById")
    public Optional<MaterialRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialRequestRepository.findById(id).map(materialRequestConverter::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialRequest.query")
    public PageResult<MaterialRequestDto> query(@ParameterObject MaterialRequestQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialRequestConverter::toDto);
    }

    @Operation(summary = "完成采购")
    @PostMapping("materialRequest.completePurchase")
    public MaterialRequestDto completePurchase(@Parameter(description = "物料采购计划ID") @RequestParam Long planId) {
        var plan = materialRequestService.completePurchase(planId);
        return materialRequestConverter.toDto(plan);
    }

    @Operation(summary = "继续采购")
    @PostMapping("materialRequest.pendingPurchase")
    public MaterialRequestDto pendingPurchase(@Parameter(description = "物料采购计划ID") @RequestParam Long planId) {
        var plan = materialRequestService.pendingPurchase(planId);
        return materialRequestConverter.toDto(plan);
    }

    @Operation(summary = "查询可用收料工厂")
    @GetMapping("materialRequest.getAvailableReceiveFactories")
    public List<FactoryVo> getAvailableReceiveFactories(@Parameter(description = "物料采购计划ID") @RequestParam Long planId) {
        var factories = materialRequestService.getAvailableReceiveFactories(planId);
        return factories.stream()
            .map(factoryConverter::toVo)
            .collect(Collectors.toList());
    }

}
