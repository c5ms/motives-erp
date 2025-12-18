package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionScheduleQuery;
import com.motiveschina.erp.application.service.ProductionScheduleService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "排产计划管理", description = "排产计划的管理接口")
@RequiredArgsConstructor
public class ProductionScheduleController {

    private final ProductionScheduleService productionScheduleService;
    private final ProductionScheduleConverter productionScheduleConverter;

    @Operation(summary = "分页查询")
    @GetMapping("productionSchedule.query")
    public PageResult<ProductionScheduleDto> query(@ParameterObject ProductionScheduleQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionScheduleConverter::toDto);
    }
}
