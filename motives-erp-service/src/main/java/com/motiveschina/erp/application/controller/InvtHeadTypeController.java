package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.InvtHeadTypeDto;
import com.motiveschina.erp.application.model.dto.InvtHeadTypeImportResult;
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

    @Operation(summary = "删除核注清单（含表体）")
    @PostMapping("invtHeadType.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        invtHeadTypeService.delete(id);
    }

    /**
     * 导入核注清单（兼容 Excel / PDF），当前优先支持 PDF 核注清单。
     * <p>
     * - 支持 .xls / .xlsx / .pdf 后缀文件；
     * - Service 层根据文件类型分支到不同解析逻辑；
     * - 为避免接口膨胀，仅保留一个导入入口，后续扩展 Excel 时复用该接口。
     */
    @Operation(summary = "导入核注清单（Excel / PDF）")
    @PostMapping("invtHeadType.importExcel")
    public String importExcel(
        @Parameter(description = "核注清单文件（.xls / .xlsx / .pdf）") @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "请选择要上传的文件";
        }
        String name = file.getOriginalFilename();
        if (name == null) {
            return "文件名不能为空";
        }
        String lower = name.toLowerCase();
        if (!lower.endsWith(".xls") && !lower.endsWith(".xlsx") && !lower.endsWith(".pdf")) {
            return "仅支持 .xls、.xlsx 或 .pdf 格式";
        }
        try {
            InvtHeadTypeImportResult result = invtHeadTypeService.importFile(file.getInputStream(), name);
            if (result.isSuccess()) {
                return "导入成功：1 条清单，明细 " + result.getItemCount() + " 条";
            }
            return "导入失败：" + result.getMessage();
        } catch (Exception e) {
            return "上传失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
        }
    }
}

