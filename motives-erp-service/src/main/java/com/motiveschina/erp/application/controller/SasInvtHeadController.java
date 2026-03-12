package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.SasInvtHeadDto;
import com.motiveschina.erp.application.model.dto.SasInvtHeadImportResult;
import com.motiveschina.erp.application.model.query.SasInvtHeadQuery;
import com.motiveschina.erp.application.service.SasInvtHeadService;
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
@Tag(name = "核注清单", description = "核注清单管理接口")
@RequiredArgsConstructor
public class SasInvtHeadController {

    private final SasInvtHeadService sasInvtHeadService;

    @Operation(summary = "分页查询核注清单")
    @GetMapping("sasInvtHead.query")
    public PageResult<SasInvtHeadDto> query(
        @ParameterObject SasInvtHeadQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = sasInvtHeadService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "根据ID获取核注清单详情（含表体）")
    @GetMapping("sasInvtHead.getById")
    public Optional<SasInvtHeadDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return sasInvtHeadService.getById(id);
    }

    @Operation(summary = "删除核注清单（含表体）")
    @PostMapping("sasInvtHead.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        sasInvtHeadService.delete(id);
    }

    /**
     * 导入核注清单（兼容 PDF），当前优先支持 PDF 核注清单。
     * <p>
     * - 支持 .pdf 后缀文件；
     * - Service 层根据文件类型分支到不同解析逻辑；
     * - 为避免接口膨胀，仅保留一个导入入口。
     */
    @Operation(summary = "导入核注清单（Excel / PDF）")
    @PostMapping("sasInvtHead.importExcel")
    public String importExcel(
        @Parameter(description = "核注清单文件（.pdf）") @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "请选择要上传的文件";
        }
        String name = file.getOriginalFilename();
        if (name == null) {
            return "文件名不能为空";
        }
        String lower = name.toLowerCase();
        if (!lower.endsWith(".pdf") && !lower.endsWith(".xls") && !lower.endsWith(".xlsx")) {
            return "仅支持 .pdf, .xls, .xlsx 格式";
        }
        try {
            SasInvtHeadImportResult result = sasInvtHeadService.importFile(file.getInputStream(), name);
            if (result.isSuccess()) {
                return "导入成功：1 条清单，明细 " + result.getItemCount() + " 条";
            }
            return "导入失败：" + result.getMessage();
        } catch (Exception e) {
            return "上传失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
        }
    }
}

