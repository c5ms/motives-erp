package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.TariffRateDto;
import com.motiveschina.erp.application.model.query.TariffRateQuery;
import com.motiveschina.erp.application.service.TariffRateService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@Tag(name = "关税税率管理", description = "关税税率的管理接口")
@RequiredArgsConstructor
public class TariffRateController {

    private final TariffRateService tariffRateService;

    @Operation(summary = "分页查询关税税率")
    @GetMapping("tariffRate.query")
    public PageResult<TariffRateDto> query(
        @ParameterObject TariffRateQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var result = tariffRateService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据ID获取关税税率")
    @GetMapping("tariffRate.getById")
    public Optional<TariffRateDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return tariffRateService.getById(id);
    }

    @Operation(summary = "保存关税税率")
    @PostMapping("tariffRate.save")
    public TariffRateDto save(@Valid @RequestBody TariffRateDto dto) {
        return tariffRateService.save(dto);
    }

    @Operation(summary = "删除关税税率")
    @PostMapping("tariffRate.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        tariffRateService.delete(id);
    }
}