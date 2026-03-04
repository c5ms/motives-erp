package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.InvtHeadTypeDto;
import com.motiveschina.erp.application.model.query.InvtHeadTypeQuery;
import com.motiveschina.erp.application.service.InvtHeadTypeService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@RestController
@Tag(name = "核注清单类型", description = "核注清单类型管理接口")
@RequiredArgsConstructor
public class InvtHeadTypeController {

    private final InvtHeadTypeService invtHeadTypeService;

    @Operation(summary = "分页查询核注清单类型")
    @GetMapping("invtHeadType.query")
    public PageResult<InvtHeadTypeDto> query(
        @ParameterObject InvtHeadTypeQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = invtHeadTypeService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "根据ID获取核注清单类型详情（含表体）")
    @GetMapping("invtHeadType.getById")
    public Optional<InvtHeadTypeDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return invtHeadTypeService.getById(id);
    }

    @Operation(summary = "Excel 导入核注清单类型（预留功能）")
    @PostMapping("invtHeadType.importExcel")
    public String importExcel(@Parameter(description = "Excel 文件（.xls 或 .xlsx）") @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "请选择要上传的 Excel 文件";
        }
        String name = file.getOriginalFilename();
        if (name == null || (!name.endsWith(".xls") && !name.endsWith(".xlsx"))) {
            return "仅支持 .xls 或 .xlsx 格式";
        }
        try {
            invtHeadTypeService.importExcel(file.getInputStream());
            return "导入请求已接收";
        } catch (Exception e) {
            return "上传失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
        }
    }
}

