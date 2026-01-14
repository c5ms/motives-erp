package com.motiveschina.erp.application.controller;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.converter.FactoryConverter;
import com.motiveschina.erp.application.converter.MaterialPlanConverter;
import com.motiveschina.erp.application.model.dto.MaterialPlanDto;
import com.motiveschina.erp.application.model.query.MaterialPlanQuery;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.service.MaterialPlanService;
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
@Tag(name = "物料需求计划管理", description = "物料需求计划的管理接口")
@RequiredArgsConstructor
public class MaterialPlanController {

    private final FactoryConverter factoryConverter;
    private final MaterialPlanConverter materialPlanConverter;
    private final MaterialPlanService materialPlanService;

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPlan.getById")
    public Optional<MaterialPlanDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPlanConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPlan.query")
    public PageResult<MaterialPlanDto> query(@ParameterObject MaterialPlanQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPlanService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialPlanConverter::toDto);
    }

    @Operation(summary = "完成采购")
    @PostMapping("materialPlan.completePurchase")
    public MaterialPlanDto completePurchase(@Parameter(description = "物料计划ID") @RequestParam Long planId) {
        var plan = materialPlanService.completePurchase(planId);
        return materialPlanConverter.toDto(plan);
    }

    @Operation(summary = "继续采购")
    @PostMapping("materialPlan.pendingPurchase")
    public MaterialPlanDto pendingPurchase(@Parameter(description = "物料计划ID") @RequestParam Long planId) {
        var plan = materialPlanService.pendingPurchase(planId);
        return materialPlanConverter.toDto(plan);
    }

    @Operation(summary = "查询可用收料工厂")
    @GetMapping("materialPlan.getAvailableReceiveFactories")
    public List<FactoryVo> getAvailableReceiveFactories(@Parameter(description = "物料计划ID") @RequestParam Long planId) {
        var factories = materialPlanService.getAvailableReceiveFactories(planId);
        return factories.stream()
            .map(factoryConverter::toVo)
            .collect(Collectors.toList());
    }

}
