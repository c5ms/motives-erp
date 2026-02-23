package com.motiveschina.erp.application.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import com.motiveschina.erp.application.converter.SysFileConverter;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.query.SysFileQuery;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.file.SysFileRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.file.FileStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysFileService {
    private static final long MAX_FILE_SIZE = 100 * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        "jpg", "jpeg", "png", "gif", "bmp", "webp",
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
        "txt", "csv", "zip", "rar", "7z",
        "mp4", "avi", "mov", "wmv", "sql"
    );
    private final SysFileRepository sysFileRepository;
    private final FileStore fileStore;
    private final FileManager fileManager;
    private final SysFileConverter sysFileConverter;

    @Transactional(rollbackFor = Exception.class)
    public SysFileDto createFile(String directory,
                                 String name,
                                 String originalName,
                                 InputStream inputStream) throws IOException {
        if (StringUtils.isBlank(directory)) {
            directory = "/";
        }
        if (StringUtils.isBlank(name)) {
            throw BusinessException.of("文件名不能为空");
        }
        validateFileName(name);
        long fileSize = inputStream.available();
        if (fileSize > MAX_FILE_SIZE) {
            throw BusinessException.of("文件大小不能超过 " + (MAX_FILE_SIZE / 1024 / 1024) + "MB");
        }
        String extension = FileUtil.extName(name);
        if (StringUtils.isNotBlank(extension) && !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw BusinessException.of("不支持的文件类型: " + extension);
        }
        var tmp = FileUtil.createTempFile();
        try {
            FileUtil.writeFromStream(inputStream, tmp);
            var sysFile = fileManager.createFile(directory, originalName, tmp);
            sysFile.setName(name);
            sysFile.setOriginalName(originalName);
            sysFileRepository.save(sysFile);
            return sysFileConverter.toDto(sysFile);
        } finally {
            FileUtil.del(tmp);
        }
    }

    private void validateFileName(String fileName) {
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            throw BusinessException.of("文件名包含非法字符");
        }
        if (fileName.length() > 500) {
            throw BusinessException.of("文件名长度不能超过500个字符");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(SysFile file) {
        try {
            try {
                fileStore.remove(Paths.get(file.getStorePath()));
            } finally {
                sysFileRepository.delete(file);
            }
        } catch (IOException e) {
            throw BusinessException.of("文件删除失败，可能是因为文件存储的问题", e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var file = sysFileRepository.require(id);
        delete(file);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> fileIds) {
        for (SysFile sysFile : sysFileRepository.findAllById(fileIds)) {
            try {
                fileStore.remove(Path.of(sysFile.getStorePath()));
            } catch (IOException e) {
                log.error("文件删除失败，可能是因为文件存储的问题，{}", sysFile.getPath(), e);
            }
            sysFileRepository.delete(sysFile);
        }
    }

    public SysFile getById(Long id) {
        return sysFileRepository.require(id);
    }

    public Optional<SysFileDto> getDtoById(Long id) {
        return sysFileRepository.findById(id).map(sysFileConverter::toDto);
    }

    public InputStream inputStream(SysFile sysFile) throws IOException {
        return fileManager.inputStream(sysFile);
    }

    public String getContentAsString(SysFile sysFile) throws IOException {
        try (var inputStream = fileManager.inputStream(sysFile)) {
            return IoUtil.readUtf8(inputStream);
        }
    }

    @Transactional(readOnly = true)
    public Page<SysFileDto> query(SysFileQuery query, Pageable pageable) {
        return sysFileRepository.findAll(buildSysFileSpec(query), pageable).map(sysFileConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<SysFileDto> list(SysFileQuery query, Sort sort) {
        return sysFileRepository.findAll(buildSysFileSpec(query), sort).stream()
            .map(sysFileConverter::toDto)
            .toList();
    }

    private org.springframework.data.jpa.domain.Specification<SysFile> buildSysFileSpec(SysFileQuery query) {
        return Specifications.query(SysFile.class)
            .and(StringUtils.isNotBlank(query.getDirectory()), (root, q, b) -> b.equal(root.get("directory"), query.getDirectory()))
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getExtension()), (root, q, b) -> b.equal(root.get("extension"), query.getExtension()))
            .and(StringUtils.isNotBlank(query.getBizType()), (root, q, b) -> b.equal(root.get("bizType"), query.getBizType()))
            .and(Objects.nonNull(query.getBizId()), (root, q, b) -> b.equal(root.get("bizId"), query.getBizId()))
            .getSpec();
    }

    @Transactional(readOnly = true)
    public Collection<SysFileDto> list(String directory) {
        SysFileQuery query = new SysFileQuery();
        query.setDirectory(directory);
        return list(query, Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<SysFileDto> queryAll(Pageable pageable) {
        return sysFileRepository.findAll(pageable).map(sysFileConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<SysFileDto> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return sysFileRepository.findAllById(ids).stream()
            .map(sysFileConverter::toDto)
            .toList();
    }
}
