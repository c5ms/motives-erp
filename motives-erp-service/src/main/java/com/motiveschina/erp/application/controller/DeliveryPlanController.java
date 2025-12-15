package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.DeliveryPlanConverter;
import com.motiveschina.erp.application.model.dto.DeliveryPlanDto;
import com.motiveschina.erp.application.model.query.DeliveryPlanQuery;
import com.motiveschina.erp.application.service.DeliveryPlanService;
import com.motiveschina.erp.application.service.support.DeliveryPlanManager;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "出货计划管理", description = "出货计划的管理接口")
@RequiredArgsConstructor
public class DeliveryPlanController {

    private final DeliveryPlanService deliveryPlanService;
    private final DeliveryPlanConverter deliveryPlanConverter;
    private final DeliveryPlanManager deliveryPlanManager;

    @Operation(summary = "分页查询")
    @GetMapping("deliveryPlan.query")
    public PageResult<DeliveryPlanDto> query(@ParameterObject DeliveryPlanQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = deliveryPlanService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(deliveryPlanConverter::toDto);
    }

    @Operation(summary = "出运完成")
    @PostMapping("deliveryPlan.completeDelivery")
    @Transactional(rollbackFor = Exception.class)
    public void completeDelivery(@Parameter(description = "出货计划ID") @RequestParam Long planId) {
        deliveryPlanManager.completeDelivery(planId);
    }
}
