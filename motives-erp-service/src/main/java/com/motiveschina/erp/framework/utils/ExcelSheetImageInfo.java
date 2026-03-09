package com.motiveschina.erp.framework.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class ExcelSheetImageInfo {

    private byte[] data;
    private String contentType;
    private Integer row;
    private Integer col;

    public void writeToFile(String filePath) throws IOException {
        writeToFile(this.data, filePath);
    }

    public void writeToFile(File file) throws IOException {
        writeToFile(this.data, file);
    }

    public static void writeToFile(byte[] data, Path path) throws IOException {
        if (data == null) {
            throw new IOException("二进制数据为空，无法写入");
        }
        Files.write(path, data);
    }

    public static void writeToFile(byte[] data, String filePath) throws IOException {
        writeToFile(data, Path.of(filePath));
    }

    public static void writeToFile(byte[] data, File file) throws IOException {
        writeToFile(data, file.toPath());
    }
}
