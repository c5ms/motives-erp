package com.motiveschina.erp.application.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.converter.SysFileConverter;
import com.motiveschina.erp.application.infra.FileManager;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.query.SysFileQuery;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.file.SysFileRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.util.*;

/**
 * 系统文件服务
 * 定位：应用层业务用例
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysFileService {

    private final FileManager fileManager;
    private final SysFileRepository sysFileRepository;
    private final SysFileConverter sysFileConverter;

    /**
     * 上传文件（前端专用）。
     *
     * 校验规则：
     * - 文件大小不超过100MB
     * - 扩展名在白名单内
     * - 文件名不含非法字符（"..", "/", "\\"）
     * - 文件名长度不超过500字符
     *
     * @param category      业务单据类型（如PurchaseOrder、MaterialReceipt）
     * @param bizId         业务单据ID
     * @param name          文件名（如为空则使用originalName）
     * @param originalName  原始文件名
     * @param inputStream   文件流
     * @param fileType      文件类型（列表级文件管理时使用）
     * @param displayName   显示名称（用户自定义）
     * @return 文件DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SysFileDto upload(String category,
                              Long bizId,
                              String name,
                              String originalName,
                              InputStream inputStream,
                              String fileType,
                              String displayName) throws IOException {
        if (StringUtils.isBlank(name)) {
            name = originalName;
        }
        validateFileName(name);
        validateFileExtension(name);

        long fileSize = inputStream.available();
        if (fileSize > SystemConstants.FILE_MAX_SIZE) {
            throw BusinessException.of("文件大小不能超过 " + (SystemConstants.FILE_MAX_SIZE / 1024 / 1024) + "MB");
        }

        var tmp = FileUtil.createTempFile();
        try {
            FileUtil.writeFromStream(inputStream, tmp);
            var sysFile = fileManager.store(category, bizId, originalName, tmp);
            sysFile.setName(name);
            sysFile.setFileType(fileType);
            sysFile.setDisplayName(displayName);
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

    private void validateFileExtension(String fileName) {
        String extension = FileUtil.extName(fileName);
        if (StringUtils.isNotBlank(extension) && !SystemConstants.FILE_ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw BusinessException.of("不支持的文件类型: " + extension);
        }
    }

    /**
     * 删除文件（运维专用）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) throws IOException {
        SysFile file = sysFileRepository.require(id);
        fileManager.remove(file);
    }

    /**
     * 批量删除文件（运维专用）。
     *
     * 注意：文件删除失败会抛出异常，触发事务回滚，确保数据一致性。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> fileIds) throws IOException {
        for (SysFile sysFile : sysFileRepository.findAllById(fileIds)) {
            fileManager.remove(sysFile);
        }
    }

    @Transactional(readOnly = true)
    public SysFile getById(Long id) {
        return sysFileRepository.require(id);
    }

    @Transactional(readOnly = true)
    public Optional<SysFileDto> getDtoById(Long id) {
        return sysFileRepository.findById(id).map(sysFileConverter::toDto);
    }

    @Transactional(readOnly = true)
    public InputStream inputStream(SysFile sysFile) throws IOException {
        return fileManager.load(sysFile);
    }

    @Transactional(readOnly = true)
    public String getContentAsString(SysFile sysFile) throws IOException {
        try (var inputStream = fileManager.load(sysFile)) {
            return IoUtil.readUtf8(inputStream);
        }
    }

    @Transactional(readOnly = true)
    public Page<SysFileDto> query(SysFileQuery query, Pageable pageable) {
        var spec = Specifications.query(SysFile.class)
            .and(StringUtils.isNotBlank(query.getCategory()), (root, q, b) -> b.equal(root.get(SysFile.Fields.category), query.getCategory()))
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(SysFile.Fields.name), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getExtension()), (root, q, b) -> b.equal(root.get(SysFile.Fields.extension), query.getExtension()))
            .getSpec();
        return sysFileRepository.findAll(spec, pageable).map(sysFileConverter::toDto);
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

    @Transactional(readOnly = true)
    public List<SysFileDto> listByBiz(String category, Long bizId) {
        return fileManager.listByBiz(category, bizId).stream()
            .map(sysFileConverter::toDto)
            .toList();
    }

}
