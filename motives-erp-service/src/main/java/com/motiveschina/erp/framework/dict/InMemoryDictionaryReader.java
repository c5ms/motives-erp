package com.motiveschina.erp.framework.dict;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The dictionaryReader reads dictionaries from memory, and dictionary entries from memory, clears all dictionaries.
 * <p>
 * Notice:This class is not thread safe. So you can just initialize this class before the application is launched.
 */
public class InMemoryDictionaryReader implements DictionaryReader {

    private final List<Dictionary> dictionaries = new ArrayList<>();

    public InMemoryDictionaryReader() {

    }

    public InMemoryDictionaryReader(List<Dictionary> dictionaries) {
        this.dictionaries.addAll(dictionaries);
    }

    public void addDictionary(Dictionary dictionary) {
        dictionaries.add(dictionary);
    }

    public void clear() {
        dictionaries.clear();
    }

    @Override
    public Optional<Dictionary> getDictionary(String code) {
        return dictionaries.stream().filter(dictionary -> dictionary.isCode(code)).findFirst();
    }

    @Override
    public Optional<DictionaryEntry> getEntry(String dictionaryCode, String entryCode) {
        return getDictionary(dictionaryCode).flatMap(dictionary -> dictionary.getEntry(entryCode));
    }

    @Override
    public List<Dictionary> listAllDictionaries() {
        return dictionaries;
    }
}
