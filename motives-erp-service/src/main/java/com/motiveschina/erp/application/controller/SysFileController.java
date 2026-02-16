package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.SysFileConverter;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.query.SysFileQuery;
import com.motiveschina.erp.application.service.SysFileService;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.file.SysFileRepository;
import com.motiveschina.erp.framework.core.PageResult;
import com.motiveschina.erp.framework.web.Download;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@Tag(name = "系统文件管理", description = "系统文件的管理接口")
@RequiredArgsConstructor
public class SysFileController {

    private final SysFileService sysFileService;
    private final SysFileConverter sysFileConverter;
    private final SysFileRepository sysFileRepository;

    @Operation(summary = "上传文件")
    @PostMapping("sysFile.upload")
    public SysFileDto upload(@Parameter(description = "目录") @RequestParam String directory,
                             @Parameter(description = "名称") @RequestParam(required = false) String name,
                             @Parameter(description = "文件") @RequestParam("file") MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            originalName = "unknown";
        }
        if (name == null) {
            name = originalName;
        }
        SysFile sysFile = sysFileService.createFile(directory, name, originalName, file.getInputStream());
        return sysFileConverter.toDto(sysFile);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("sysFile.getById")
    public Optional<SysFileDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return sysFileRepository.findById(id).map(sysFileConverter::toDto);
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
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(sysFileConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("sysFile.list")
    public List<SysFileDto> list(@ParameterObject SysFileQuery query,
                                 @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        if (query == null) {
            query = new SysFileQuery();
        }
        var files = sysFileService.list(query, sort);
        return files.stream().map(sysFileConverter::toDto).collect(Collectors.toList());
    }

    @Operation(summary = "查询所有文件（分页）")
    @GetMapping("sysFile.queryAll")
    public PageResult<SysFileDto> queryAll(@ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = sysFileService.queryAll(pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(sysFileConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("sysFile.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        SysFile sysFile = sysFileService.getById(id);
        sysFileService.delete(sysFile);
    }

    @Operation(summary = "批量删除")
    @PostMapping("sysFile.deleteByIds")
    public void deleteByIds(@RequestBody List<Long> fileIds) {
        sysFileService.delete(fileIds);
    }

    @Operation(summary = "根据ID列表查询")
    @PostMapping("sysFile.listByIds")
    public List<SysFileDto> listByIds(@RequestBody List<Long> ids) {
        var files = sysFileService.listByIds(ids);
        return files.stream().map(sysFileConverter::toDto).collect(Collectors.toList());
    }
}
