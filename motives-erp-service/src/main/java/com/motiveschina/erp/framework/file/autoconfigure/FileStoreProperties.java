package com.motiveschina.erp.framework.file.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties("motives.file.store")
public class FileStoreProperties {

    /**
     * 存储器类型
     */
    private StoreType type = StoreType.local;
    /**
     * 本地文件存储路径
     */
    private String root = System.getProperty("user.dir") + "/upload";

    /**
     * MinIo 客户端实现
     */
    private MinIo minIo;

    @Data
    public static class MinIo {
        private String bucket;
        private String endpoint;
        private String accessKey;
        private String secretKey;
    }

    public enum StoreType {
        local,
    }
}
