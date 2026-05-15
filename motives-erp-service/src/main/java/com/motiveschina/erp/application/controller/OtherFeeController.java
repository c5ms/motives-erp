package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.dto.OtherFeeSimpleDto;
import com.motiveschina.erp.application.model.query.OtherFeeQuery;
import com.motiveschina.erp.application.service.OtherFeeService;
import com.motiveschina.erp.application.converter.OtherFeeConverter;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeCostStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeStatus;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * 其他费用单据 REST 接口
 *
 * 提供费用登记单的 CRUD、提交等 HTTP 接口。
 */
@RestController
@Tag(name = "费用登记", description = "费用登记管理接口")
@RequiredArgsConstructor
public class OtherFeeController {

    private final OtherFeeService otherFeeService;
    private final OtherFeeRepository otherFeeRepository;
    private final OtherFeeConverter otherFeeConverter;

    @Operation(summary = "保存费用登记单")
    @PostMapping("otherFee.save")
    public OtherFeeDto save(@Validated @RequestBody OtherFeeDto dto) {
        return otherFeeService.save(dto);
    }

    @Operation(summary = "删除费用登记单")
    @PostMapping("billFee.delete")
    public void delete(@Parameter(description = "ID") @RequestParam("id") Long id) {
        otherFeeService.delete(id);
    }

    @Operation(summary = "提交费用登记单")
    @PostMapping("billFee.submit")
    public OtherFeeDto submit(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return otherFeeService.submit(id);
    }

    @Operation(summary = "根据ID获取费用登记单")
    @GetMapping("billFee.getById")
    public Optional<OtherFeeDto> getById(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return otherFeeService.getById(id);
    }

    @Operation(summary = "分页查询费用登记单")
    @GetMapping("otherFee.query")
    public PageResult<OtherFeeDto> query(@ParameterObject OtherFeeQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var page = otherFeeService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "查询可用于成本单关联的费用")
    @GetMapping("otherFee.listAvailableForCost")
    public java.util.List<OtherFeeSimpleDto> listAvailableForCost() {
        return otherFeeRepository.findAll().stream()
            .filter(f -> f.getStatus() == OtherFeeStatus.SUBMITTED)
            .filter(f -> f.getCostStatus() == null || f.getCostStatus() == OtherFeeCostStatus.NOT_ASSOCIATED)
            .map(this::toSimpleDto)
            .toList();
    }

    private OtherFeeSimpleDto toSimpleDto(OtherFee entity) {
        var dto = new OtherFeeSimpleDto();
        dto.setId(entity.getId());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setFeeType(entity.getFeeType());
        dto.setAmount(entity.getAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setAmountUsd("USD".equals(entity.getCurrency()) ? entity.getAmount() : null);
        dto.setRemark(entity.getRemark());
        return dto;
    }
}

