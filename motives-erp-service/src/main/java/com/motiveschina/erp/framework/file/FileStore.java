package com.motiveschina.erp.framework.file;

import org.apache.commons.io.IOUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/**
 * 文件系统服务,用来读写遍历文件.
 * 默认是根据文件输入流来操作文件,支持直接使用 byte[]
 */
public interface FileStore {

    /**
     * 存储文件,根据存储器不同，可能无法保证文件期望存储路径，和实际存储路径一致，最终存储路径有存储器决定。
     * 因为个别存储器实现，可能不太适合将大量文件放置同一目录下，会使用日期分割
     *
     * @param name 存储的目标路径  （建议位置）
     * @param is   数据读取留,注意:操作之后不会关闭流,请自行关闭!
     * @return path 真实存储的路径
     * @throws IOException 当IO流操作错误的时候
     */
    Path store(String name, InputStream is) throws IOException;

    /**
     * 删除文件
     *
     * @param path 文件路径
     */
    void remove(Path path) throws IOException;

    /**
     * 列出子文件
     *
     * @param path 目录路径
     * @return 文件列表
     * @throws IOException 当IO流操作错误的时候
     */
    List<Path> list(Path path) throws IOException;

    /**
     * 读取文件
     *
     * @param path 文件路径
     * @return 文件读取输入流, 如果无法找到文件, 则返回null
     * @throws IOException 当IO流操作错误的时候
     */
    InputStream load(Path path) throws IOException;

    /**
     * 下载文件到本地
     *
     * @param origin 服务器文件
     * @param target 目标地址
     * @throws IOException 当IO流操作错误的时候
     */
    void download(Path origin, Path target) throws IOException;

    /**
     * 下载文件到本地临时目录
     *
     * @param path 文件服务器地址
     * @return 下载下来的文件, 如果下载失败, 则返回null
     * @throws IOException 当IO流操作错误的时候
     */
    default Path downloadToTemp(Path path) throws IOException {
        Path file = Files.createTempFile(UUID.randomUUID().toString(), ".temp");
        download(path, file);
        return file;
    }

    /**
     * 存储字节数组为文件
     *
     * @param name 文件路径 （建议位置）
     * @param data 文件内容
     * @return 存储的实际位置
     * @throws IOException 当IO流操作错误的时候
     */
    default Path store(String name, byte[] data) throws IOException {
        // Closing a ByteArrayInputStream has no affectation
        ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
        return this.store(name, inputStream);
    }

    /**
     * 读取文件为字节数组
     *
     * @param path 文件路径
     * @return 文件内容, 如果无法找到文件则返回null
     * @throws IOException 当读取IO失败的时候
     */
    default byte[] loadBytes(Path path) throws IOException {
        try (InputStream is = this.load(path)) {
            if (null == is) {
                return null;
            }
            return IOUtils.toByteArray(is);
        }
    }

}
