package com.motiveschina.erp.application.service.infrastructure;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class CaffeineStore {
// ======================== 公共默认配置 (就是你指定的配置，统一维护) ========================
    /**
     * 写入后过期时间：10秒
     */
    private static final long DEFAULT_EXPIRE_SECONDS = 10;
    /**
     * 缓存最大容量
     */
    private static final int DEFAULT_MAX_SIZE = 100;
    /**
     * 缓存初始化容量
     */
    private static final int DEFAULT_INIT_CAPACITY = 10;

    // 构建你指定的默认公共配置
    private static final Cache<String, Object> cache = Caffeine.newBuilder()
        .initialCapacity(DEFAULT_INIT_CAPACITY)
        .maximumSize(DEFAULT_MAX_SIZE)
        .expireAfterWrite(DEFAULT_EXPIRE_SECONDS, TimeUnit.SECONDS)
        .build();


    public static void setCache(String key, Object value) {
        if (key != null && value != null) cache.put(key, value);
    }

    public static Object getCache(String key) {
        return key == null ? null : cache.getIfPresent(key);
    }
}
