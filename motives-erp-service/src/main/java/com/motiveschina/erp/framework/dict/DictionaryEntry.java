package com.motiveschina.erp.framework.dict;

import lombok.Builder;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public class DictionaryEntry {

    private final String code;

    private final String label;

    private final String description;

    // 字典扩展项
    private final Map<String, String> extension;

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
