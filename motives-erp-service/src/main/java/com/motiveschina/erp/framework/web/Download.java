package com.motiveschina.erp.framework.web;

import com.fasterxml.jackson.annotation.JsonIgnoreType;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

@JsonIgnoreType
@Data
@Accessors(chain = true)
public class Download {
    private String filename;
    private InputStream inputStream;
    private Handler handler;
    private String contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
    /** 可选，设置后响应带 Content-Length，部分浏览器/代理需要 */
    private Long contentLength;

    public static Download of(String filename, InputStream inputStream) {
        return new Download()
            .setFilename(filename)
            .setInputStream(inputStream);
    }

    public static Download of(String filename, Handler handler) {
        return new Download()
            .setFilename(filename)
            .setHandler(handler);
    }

    public boolean isStream() {
        return MediaType.APPLICATION_OCTET_STREAM_VALUE.equals(contentType);
    }

    @FunctionalInterface
    public interface Handler {
        void write(OutputStream os) throws IOException;
    }
}
