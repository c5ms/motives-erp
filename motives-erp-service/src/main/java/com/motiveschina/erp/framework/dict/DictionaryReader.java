package com.motiveschina.erp.framework.dict;

import com.motiveschina.erp.domain.sys.dictionary.BizDict;

import java.util.List;
import java.util.Optional;

public interface DictionaryReader {

    Optional<Dictionary> getDictionary(String code);

    Optional<DictionaryEntry> getEntry(String dictionaryCode, String entryCode);

    List<BizDict> getDictionaries();

    default String getLabelIfExist(String dictionaryCode, String entryCode) {
        return getEntry(dictionaryCode, entryCode)
            .map(DictionaryEntry::getLabel)
            .orElse("");
    }

    default Dictionary requireDictionary(String code) {
        return getDictionary(code).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("字典不存在"));
    }

    default DictionaryEntry requireEntry(String code, String entryCode) {
        return getEntry(code, entryCode).orElseThrow(() -> com.motiveschina.erp.framework.core.BusinessException.of("字典项不存在"));
    }

}
