package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.query.SysFileQuery;
import com.motiveschina.erp.application.service.SysFileService;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.framework.core.PageResult;
import com.motiveschina.erp.framework.web.Download;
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

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * 系统文件管理Controller。
 * 
 * 提供接口：
 * - 前端文件上传：upload
 * - 运维管理：query、delete、getById
 * - 文件下载/预览：download、preview
 */
@RestController
@Tag(name = "系统文件管理", description = "前端文件上传接口、运维文件管理接口")
@RequiredArgsConstructor
public class SysFileController {

    private final SysFileService sysFileService;

    @Operation(summary = "上传文件")
    @PostMapping("sysFile.upload")
    public SysFileDto upload(@Parameter(description = "业务单据类型") @RequestParam String category,
                              @Parameter(description = "业务单据ID") @RequestParam(required = false) Long bizId,
                              @Parameter(description = "名称") @RequestParam(required = false) String name,
                              @Parameter(description = "文件类型") @RequestParam(required = false) String fileType,
                              @Parameter(description = "显示名称") @RequestParam(required = false) String displayName,
                              @Parameter(description = "文件") @RequestParam("file") MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            originalName = "unknown";
        }
        if (name == null) {
            name = originalName;
        }
        return sysFileService.upload(category, bizId, name, originalName, file.getInputStream(), fileType, displayName);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("sysFile.getById")
    public Optional<SysFileDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return sysFileService.getDtoById(id);
    }

    @Operation(summary = "下载文件")
    @GetMapping("sysFile.download")
    public Download download(@Parameter(description = "ID") @RequestParam Long id) throws IOException {
        SysFile sysFile = sysFileService.getById(id);
        return Download.of(sysFile.getName(), sysFileService.inputStream(sysFile));
    }

    @Operation(summary = "预览文件")
    @GetMapping("sysFile.preview")
    public Download preview(@Parameter(description = "ID") @RequestParam Long id) throws IOException {
        SysFile sysFile = sysFileService.getById(id);
        return Download.of(sysFile.getName(), sysFileService.inputStream(sysFile)).setContentType(sysFile.getContentType());
    }

    @Operation(summary = "获取文件内容")
    @GetMapping(value = "sysFile.getContent", produces = "text/html;charset=UTF-8")
    public String getContent(@Parameter(description = "ID") @RequestParam Long id) throws IOException {
        SysFile sysFile = sysFileService.getById(id);
        return sysFileService.getContentAsString(sysFile);
    }

    @Operation(summary = "分页查询")
    @GetMapping("sysFile.query")
    public PageResult<SysFileDto> query(@ParameterObject SysFileQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = sysFileService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "删除")
    @PostMapping("sysFile.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) throws IOException {
        sysFileService.delete(id);
    }

    @Operation(summary = "批量删除")
    @PostMapping("sysFile.deleteByIds")
    public void deleteByIds(@RequestBody List<Long> fileIds) throws IOException {
        sysFileService.delete(fileIds);
    }

    @Operation(summary = "根据ID列表查询")
    @PostMapping("sysFile.listByIds")
    public List<SysFileDto> listByIds(@RequestBody List<Long> ids) {
        return sysFileService.listByIds(ids);
    }

    @Operation(summary = "根据业务单据查询附件")
    @GetMapping("sysFile.listByBiz")
    public List<SysFileDto> listByBiz(@Parameter(description = "业务单据类型") @RequestParam String category,
                                       @Parameter(description = "业务单据ID") @RequestParam Long bizId) {
        return sysFileService.listByBiz(category, bizId);
    }

}