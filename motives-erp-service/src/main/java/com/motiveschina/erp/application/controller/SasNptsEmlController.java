package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.AvailableEmlImgDto;
import com.motiveschina.erp.application.model.dto.SasNptsEmlHeadDto;
import com.motiveschina.erp.application.model.dto.SasNptsEmlImportResult;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.query.SasNptsEmlQuery;
import com.motiveschina.erp.application.service.SasNptsEmlService;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "加贸手册", description = "加贸手册电子手册管理接口")
@RequiredArgsConstructor
public class SasNptsEmlController {

    private final SasNptsEmlService sasNptsEmlService;

    @Operation(summary = "分页查询加贸手册")
    @GetMapping("sasNptsEml.query")
    public PageResult<SasNptsEmlHeadDto> query(
        @ParameterObject SasNptsEmlQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = sasNptsEmlService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "根据 ID 获取加贸手册详情（含料件、成品、单耗）")
    @GetMapping("sasNptsEml.getById")
    public Optional<SasNptsEmlHeadDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return sasNptsEmlService.getById(id);
    }

    @Operation(summary = "搜索加贸手册（用于选择器）")
    @GetMapping("sasNptsEml.search")
    public PageResult<SasNptsEmlHeadDto> search(
        @Parameter(description = "搜索关键字") @RequestParam String keyword,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = sasNptsEmlService.search(keyword, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "按加贸手册ID查询该手册下上传的导入文件列表")
    @GetMapping("sasNptsEml.listFilesByEmlHeadId")
    public List<SysFileDto> listFilesByEmlHeadId(@Parameter(description = "加贸手册ID") @RequestParam Long headId) {
        return sasNptsEmlService.listFilesByEmlHeadId(headId);
    }

    @Operation(summary = "Excel 导入加贸手册（4 个 sheet：表头、料件、成品、单耗）")
    @PostMapping("sasNptsEml.importExcel")
    public SasNptsEmlImportResult importExcel(
        @Parameter(description = "Excel 文件（.xls 或 .xlsx）") @RequestParam("file") MultipartFile file,
        @Parameter(description = "目标加贸手册ID（为空则按手册编号判断新增/覆盖）") @RequestParam(value = "headId", required = false) Long headId) {
        if (file == null || file.isEmpty()) {
            return SasNptsEmlImportResult.fail("请选择要上传的 Excel 文件");
        }
        String name = file.getOriginalFilename();
        if (name == null || (!name.endsWith(".xls") && !name.endsWith(".xlsx"))) {
            return SasNptsEmlImportResult.fail("仅支持 .xls 或 .xlsx 格式");
        }
        try {
            return sasNptsEmlService.importExcel(file.getInputStream(), headId, name);
        } catch (BusinessException e) {
            return SasNptsEmlImportResult.fail(e.getMessage());
        } catch (Exception e) {
            return SasNptsEmlImportResult.fail("上传失败：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }

    @Operation(summary = "删除加贸手册（含表体）")
    @PostMapping("sasNptsEml.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        sasNptsEmlService.delete(id);
    }

    @Operation(summary = "按加工厂新建加贸手册草稿")
    @PostMapping("sasNptsEml.createByFactory")
    public SasNptsEmlHeadDto createByFactory(@Parameter(description = "加工厂ID") @RequestParam Long factoryId) {
        return sasNptsEmlService.createByFactory(factoryId);
    }

    @Operation(summary = "提交加贸手册")
    @PostMapping("sasNptsEml.submit")
    public SasNptsEmlHeadDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return sasNptsEmlService.submit(id);
    }

    @Operation(summary = "查询加贸手册关联的排产列表")
    @GetMapping("sasNptsEml.listSchedulesByEmlHeadId")
    public List<ProductionScheduleDto> listSchedulesByEmlHeadId(@Parameter(description = "加贸手册ID") @RequestParam Long headId) {
        return sasNptsEmlService.listSchedulesByEmlHeadId(headId);
    }

    @Operation(summary = "查询可关联的排产列表（同工厂且未关联手册）")
    @GetMapping("sasNptsEml.listAvailableSchedules")
    public List<ProductionScheduleDto> listAvailableSchedules(
        @Parameter(description = "加工厂ID") @RequestParam Long factoryId) {
        return sasNptsEmlService.listAvailableSchedules(factoryId);
    }

    @Operation(summary = "关联排产到加贸手册")
    @PostMapping("sasNptsEml.bindSchedules")
    public void bindSchedules(
        @Parameter(description = "手册ID") @RequestParam Long emlHeadId,
        @Parameter(description = "排产ID列表") @RequestBody List<Long> scheduleIds) {
        sasNptsEmlService.bindSchedulesToEml(emlHeadId, scheduleIds);
    }

    @Operation(summary = "查询可分配的手册料件列表")
    @GetMapping("sasNptsEml.listAvailableImgs")
    public List<AvailableEmlImgDto> listAvailableImgs(
        @Parameter(description = "搜索文本（手册编号/商品名称/商品编码/规格型号）") 
        @RequestParam(required = false) String searchText
    ) {
        return sasNptsEmlService.listAvailableImgs(searchText);
    }
}