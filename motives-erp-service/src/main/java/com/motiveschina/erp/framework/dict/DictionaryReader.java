package com.motiveschina.erp.framework.dict;

import com.motiveschina.erp.domain.common.dictionary.BizDict;

import java.util.List;
import java.util.Optional;

import static com.motiveschina.erp.framework.dict.Dictionary.DICTIONARY_ENTRY_NOT_FOUND;
import static com.motiveschina.erp.framework.dict.Dictionary.DICTIONARY_NOT_FOUND;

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
        return getDictionary(code).orElseThrow(DICTIONARY_NOT_FOUND::toException);
    }

    default DictionaryEntry requireEntry(String code, String entryCode) {
        return getEntry(code, entryCode).orElseThrow(DICTIONARY_ENTRY_NOT_FOUND::toException);
    }

}
