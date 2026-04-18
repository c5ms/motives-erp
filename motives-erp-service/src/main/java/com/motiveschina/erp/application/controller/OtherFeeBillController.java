package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.OtherFeeBillDto;
import com.motiveschina.erp.application.model.query.OtherFeeBillQuery;
import com.motiveschina.erp.application.service.OtherFeeBillService;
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
public class OtherFeeBillController {

    private final OtherFeeBillService otherFeeBillService;

    @Operation(summary = "保存费用登记单")
    @PostMapping("billFee.save")
    public OtherFeeBillDto save(@Validated @RequestBody OtherFeeBillDto dto) {
        return otherFeeBillService.save(dto);
    }

    @Operation(summary = "删除费用登记单")
    @PostMapping("billFee.delete")
    public void delete(@Parameter(description = "ID") @RequestParam("id") Long id) {
        otherFeeBillService.delete(id);
    }

    @Operation(summary = "提交费用登记单")
    @PostMapping("billFee.submit")
    public OtherFeeBillDto submit(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return otherFeeBillService.submit(id);
    }

    @Operation(summary = "根据ID获取费用登记单")
    @GetMapping("billFee.getById")
    public Optional<OtherFeeBillDto> getById(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return otherFeeBillService.getById(id);
    }

    @Operation(summary = "分页查询费用登记单")
    @GetMapping("billFee.query")
    public PageResult<OtherFeeBillDto> query(@ParameterObject OtherFeeBillQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var page = otherFeeBillService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }
}

