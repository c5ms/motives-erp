package com.motiveschina.erp.application.service.support;

import cn.hutool.core.io.FileUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.file.SysFileRepository;
import com.motiveschina.erp.framework.file.FileStore;
import lombok.Cleanup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileManager {

    private final FileStore fileStore;
    private final SysFileRepository sysFileRepository;

    public SysFile createFile(String directory, String name, byte[] bytes) throws IOException {
        try (var inputStream = new ByteArrayInputStream(bytes)) {
            return createFile(directory, name, inputStream);
        }
    }

    public SysFile createFile(String directory, String name, InputStream inputStream) throws IOException {
        var tmp = FileUtil.createTempFile();
        try {
            FileUtil.writeFromStream(inputStream, tmp);
            var sysFile = createFile(directory, name, tmp);
            sysFile.setName(name);
            sysFile.setOriginalName(name);
            sysFileRepository.save(sysFile);
            return sysFile;
        } finally {
            FileUtil.del(tmp);
        }
    }

    public SysFile createFile(String directory, String name, File file) throws IOException {
        var size = file.length();
        var originalName = file.getName();
        var hash = DigestUtil.md5Hex(originalName);
        var extension = FileUtil.extName(name);
        var uniqueFileName = UUID.randomUUID().toString().replace("-", "");
        if (StringUtils.isNotBlank(extension)) {
            uniqueFileName = uniqueFileName + "." + extension;
        }

        @Cleanup
        var tmpIs = new FileInputStream(file);
        var storePath = fileStore.store(uniqueFileName, tmpIs);

        var sysFile = new SysFile();
        sysFile.setName(name);
        sysFile.setSize(size);
        sysFile.setOriginalName(originalName);
        sysFile.setContentType(FileUtil.getMimeType(name));
        sysFile.setType(FileUtil.getType(file));
        sysFile.setExtension(StringUtils.isNotBlank(extension) ? extension : "");
        sysFile.setDirectory(directory);
        sysFile.setStorePath(storePath.toString());
        sysFile.setHash(hash);
        sysFileRepository.save(sysFile);
        return sysFile;
    }

    public void updateFile(Long id, String name, byte[] bytes) throws IOException {
        var sysFile = sysFileRepository.require(id);
        try (var inputStream = new ByteArrayInputStream(bytes)) {
            fileStore.remove(Paths.get(sysFile.getStorePath()));
            fileStore.store(name, inputStream);
            sysFile.setName(name);
            sysFile.setOriginalName(name);
            sysFileRepository.save(sysFile);
        }
    }

    public void removeFile(Long id) throws IOException {
        var sysFile = sysFileRepository.require(id);
        fileStore.remove(Paths.get(sysFile.getStorePath()));
        sysFileRepository.delete(sysFile);
    }

    /**
     * download the file into local disk, be-careful you shell delete the file after using it.
     *
     * @param file the file of the system
     * @return the file on the disk
     * @throws IOException if the file-Store has any IO exception, i.e. the local disk has no space.
     */
    public Path downloadToLocal(SysFile file) throws IOException {
        return fileStore.downloadToTemp(Paths.get(file.getStorePath()));
    }

    public InputStream inputStream(SysFile sysFile) throws IOException {
        return fileStore.load(Paths.get(sysFile.getStorePath()));
    }

}
