package com.motiveschina.erp.framework.dict;

import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Getter
public class Dictionary {
    public static final ErrorCode DICTIONARY_IS_EMPTY = SimpleErrorCode.of("DICTIONARY_IS_EMPTY", "字典为空");
    public static final ErrorCode DICTIONARY_NOT_FOUND = SimpleErrorCode.of("DICTIONARY_NOT_FOUND", "字典不存在");
    public static final ErrorCode DICTIONARY_ENTRY_NOT_FOUND = SimpleErrorCode.of("DICTIONARY_ENTRY_NOT_FOUND", "字典项不存在");
    public static final ErrorCode DICTIONARY_ENTRY_CODE_DUPLICATE = SimpleErrorCode.of("DICTIONARY_ENTRY_CODE_DUPLICATE", "字典项编码重复");

    private final String code;
    private final String label;

    private final Map<String, DictionaryEntry> entries = new HashMap<>();

    private Dictionary(String code, String label, List<DictionaryEntry> entries) {
        this.code = code;
        this.label = label;

        if (null != entries) {
            entries.forEach(entry -> this.entries.put(entry.getCode(), entry));
            AssertionUtils.must(this.entries.size() == entries.size(), DICTIONARY_ENTRY_CODE_DUPLICATE);
        }

        AssertionUtils.mustNot(this.entries.isEmpty(), DICTIONARY_IS_EMPTY);
    }

    public static Dictionary of(String code, String label, List<DictionaryEntry> entries) {
        return new Dictionary(code, label, entries);
    }

    public Optional<DictionaryEntry> getEntry(String code) {
        return Optional.ofNullable(entries.get(code));
    }

    protected boolean isCode(String code) {
        return Strings.CS.equals(this.code, code);
    }

}
