package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionRequestConverter;
import com.motiveschina.erp.application.model.dto.ProductionRequestDto;
import com.motiveschina.erp.application.model.query.ProductionRequestQuery;
import com.motiveschina.erp.application.service.ProductionRequestService;
import com.motiveschina.erp.domain.production.request.ProductionRequestRepository;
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

import java.util.Optional;

@RestController
@Tag(name = "生产需求管理", description = "生产需求的管理接口")
@RequiredArgsConstructor
public class ProductionRequestController {

    private final ProductionRequestService productionRequestService;
    private final ProductionRequestConverter productionRequestConverter;
    private final ProductionRequestRepository productionRequestRepository;

    @Operation(summary = "根据ID获取")
    @GetMapping("productionRequest.getById")
    public Optional<ProductionRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionRequestRepository.findById(id).map(productionRequestConverter::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionRequest.query")
    public PageResult<ProductionRequestDto> query(@ParameterObject ProductionRequestQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionRequestConverter::toDto);
    }

    @Operation(summary = "完成排产")
    @PostMapping("productionRequest.completeSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionRequestDto completeSchedule(@Parameter(description = "生产需求ID") @RequestParam Long planId) {
        var plan = productionRequestService.completeSchedule(planId);
        return productionRequestConverter.toDto(plan);
    }

    @Operation(summary = "继续排产")
    @PostMapping("productionRequest.pendingSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionRequestDto unCompleteSchedule(@Parameter(description = "生产需求ID") @RequestParam Long planId) {
        var plan = productionRequestService.pendingSchedule(planId);
        return productionRequestConverter.toDto(plan);
    }

    @Operation(summary = "完成生产")
    @PostMapping("productionRequest.completeProduction")
    @Transactional(rollbackFor = Exception.class)
    public ProductionRequestDto completeProduction(@Parameter(description = "生产需求ID") @RequestParam Long planId) {
        var plan = productionRequestService.completeProduction(planId);
        return productionRequestConverter.toDto(plan);
    }

    @Operation(summary = "继续生产")
    @PostMapping("productionRequest.pendingProduction")
    @Transactional(rollbackFor = Exception.class)
    public ProductionRequestDto unCompleteProduction(@Parameter(description = "生产需求ID") @RequestParam Long planId) {
        var plan = productionRequestService.pendingProduction(planId);
        return productionRequestConverter.toDto(plan);
    }
}
