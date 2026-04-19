package com.motiveschina.erp.application.infra;

import cn.hutool.core.io.FileUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.file.SysFileRepository;
import com.motiveschina.erp.framework.file.FileStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Path;
import java.util.UUID;

/**
 * 文件管理器（Infra层）。
 * 
 * 职责：纯技术基础设施，负责文件物理存储和SysFile实体创建。
 * 
 * 特点：
 * - 不包含任何业务校验逻辑（大小、扩展名等由调用方负责）
 * - 被SysFileService和业务系统共同调用
 * - 文件存储使用UUID命名，避免冲突
 * - 计算文件内容MD5哈希，用于完整性校验
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FileManager {

    private final FileStore fileStore;
    private final SysFileRepository sysFileRepository;

    /**
     * 存储文件（File版本）。
     *
     * @param category      业务分类（由调用方决定）
     * @param originalName  原始文件名
     * @param file          文件对象
     * @return SysFile实体
     */
    public SysFile store(String category, String originalName, File file) throws IOException {
        long size = file.length();
        String extension = FileUtil.extName(originalName);
        String uniqueFileName = UUID.randomUUID().toString().replace("-", "");
        if (StringUtils.isNotBlank(extension)) {
            uniqueFileName = uniqueFileName + "." + extension;
        }

        Path storePath = fileStore.store(uniqueFileName, new FileInputStream(file));

        String contentHash = DigestUtil.md5Hex(file);

        SysFile sysFile = new SysFile();
        sysFile.setName(uniqueFileName);
        sysFile.setSize(size);
        sysFile.setOriginalName(originalName);
        sysFile.setContentType(FileUtil.getMimeType(originalName));
        sysFile.setType(FileUtil.getType(file));
        sysFile.setExtension(StringUtils.isNotBlank(extension) ? extension : "");
        sysFile.setCategory(category);
        sysFile.setStorePath(storePath.toString());
        sysFile.setHash(contentHash);

        return sysFileRepository.save(sysFile);
    }

    /**
     * 存储文件（InputStream版本）。
     *
     * @param category      业务分类
     * @param originalName  原始文件名
     * @param inputStream   文件流
     * @return SysFile实体
     */
    public SysFile store(String category, String originalName, InputStream inputStream) throws IOException {
        var tmp = FileUtil.createTempFile();
        try {
            FileUtil.writeFromStream(inputStream, tmp);
            return store(category, originalName, tmp);
        } finally {
            FileUtil.del(tmp);
        }
    }

    /**
     * 存储文件（byte[]版本）。
     *
     * @param category      业务分类
     * @param originalName  原始文件名
     * @param data          文件内容
     * @return SysFile实体
     */
    public SysFile store(String category, String originalName, byte[] data) throws IOException {
        return store(category, originalName, new ByteArrayInputStream(data));
    }

    /**
     * 删除文件（物理文件+数据库记录）。
     *
     * 注意：此方法不做业务判断，调用方需自行决定是否删除。
     */
    public void remove(SysFile sysFile) throws IOException {
        fileStore.remove(Path.of(sysFile.getStorePath()));
        sysFileRepository.delete(sysFile);
        sysFileRepository.flush();
    }

    /**
     * 读取文件内容。
     */
    public InputStream load(SysFile sysFile) throws IOException {
        return fileStore.load(Path.of(sysFile.getStorePath()));
    }

    /**
     * 下载文件到本地临时目录。
     */
    public Path downloadToLocal(SysFile file) throws IOException {
        return fileStore.downloadToTemp(Path.of(file.getStorePath()));
    }

}