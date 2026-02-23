package com.motiveschina.erp.framework.dict;

import lombok.Builder;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @param extension 字典扩展项
 */
public record DictionaryEntry(String code, String label, String description, Map<String, String> extension) {

    @Builder
    public DictionaryEntry(String code, String label, String description, Map<String, String> extension) {
        this.code = code;
        this.label = label;
        this.description = description;
        this.extension = Optional.ofNullable(extension).orElseGet(HashMap::new);
    }

    public <T> T getAttribute(String key, Class<T> tClass) {
        return tClass.cast(extension.get(key));
    }

    public String getAttribute(String key) {
        return extension.get(key);
    }

}
