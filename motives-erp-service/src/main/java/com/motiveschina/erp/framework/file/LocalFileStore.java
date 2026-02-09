package com.motiveschina.erp.framework.file;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
public class LocalFileStore implements FileStore {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private final Path rootPath;

    public LocalFileStore() {
        String userDir = System.getProperty("user.dir");
        this.rootPath = Paths.get(userDir, "upload");
        ensureDirectoryExists(rootPath);
    }

    public LocalFileStore(String rootPath) {
        this.rootPath = Paths.get(rootPath);
        ensureDirectoryExists(this.rootPath);
    }

    private void ensureDirectoryExists(Path path) {
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("创建文件存储目录: {}", path.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("创建文件存储目录失败: {}", path, e);
            throw new RuntimeException("无法创建文件存储目录: " + path, e);
        }
    }

    @Override
    public Path store(String name, InputStream is) throws IOException {
        String datePath = LocalDate.now().format(DATE_FORMATTER);
        Path dateDir = Paths.get(datePath);
        Path actualPath = dateDir.resolve(name);
        Path targetPath = resolvePath(actualPath);
        Path parentDir = targetPath.getParent();
        if (parentDir != null) {
            Files.createDirectories(parentDir);
        }
        try (InputStream inputStream = is) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }
        return actualPath;
    }

    @Override
    public void remove(Path path) throws IOException {
        Path targetPath = resolvePath(path);
        if (Files.exists(targetPath)) {
            Files.delete(targetPath);
            deleteEmptyParentDirectories(targetPath.getParent());
        }
    }

    private void deleteEmptyParentDirectories(Path dir) {
        if (dir == null || dir.equals(rootPath)) {
            return;
        }
        try {
            if (Files.exists(dir) && Files.isDirectory(dir)) {
                try (Stream<Path> stream = Files.list(dir)) {
                    if (stream.findAny().isEmpty()) {
                        Files.delete(dir);
                        deleteEmptyParentDirectories(dir.getParent());
                    }
                }
            }
        } catch (IOException e) {
            log.warn("删除空目录失败: {}", dir, e);
        }
    }

    @Override
    public List<Path> list(Path path) throws IOException {
        Path targetPath = resolvePath(path);
        if (!Files.exists(targetPath) || !Files.isDirectory(targetPath)) {
            return new ArrayList<>();
        }
        List<Path> result = new ArrayList<>();
        try (Stream<Path> stream = Files.list(targetPath)) {
            stream.forEach(filePath -> {
                Path relativePath = rootPath.relativize(filePath);
                result.add(relativePath);
            });
        }
        return result;
    }

    @Override
    public InputStream load(Path path) throws IOException {
        Path targetPath = resolvePath(path);
        if (!Files.exists(targetPath)) {
            return new ByteArrayInputStream(new byte[0]);
        }
        return Files.newInputStream(targetPath);
    }

    @Override
    public void download(Path origin, Path target) throws IOException {
        Path sourcePath = resolvePath(origin);
        if (!Files.exists(sourcePath)) {
            throw new IOException("源文件不存在: " + origin);
        }
        Path targetParent = target.getParent();
        if (targetParent != null) {
            Files.createDirectories(targetParent);
        }
        Files.copy(sourcePath, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private Path resolvePath(Path path) {
        String pathStr = path.toString();
        if (StringUtils.isBlank(pathStr)) {
            return rootPath;
        }
        if (pathStr.startsWith("/") || pathStr.startsWith("\\")) {
            pathStr = pathStr.substring(1);
        }
        Path resolved = rootPath.resolve(pathStr).normalize();
        if (!resolved.startsWith(rootPath)) {
            throw new SecurityException("路径越界: " + path);
        }
        return resolved;
    }
}
