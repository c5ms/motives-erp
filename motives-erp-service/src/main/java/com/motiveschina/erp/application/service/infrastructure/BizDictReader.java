package com.motiveschina.erp.application.service.infrastructure;

import com.google.common.collect.Lists;
import com.motiveschina.erp.application.config.SystemConstants;
import com.motiveschina.erp.domain.common.dictionary.BizDict;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.dict.Dictionary;
import com.motiveschina.erp.framework.dict.DictionaryEntry;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BizDictReader implements DictionaryReader {

    private final BizDictRepository bizDictRepository;

    @Override
    public Optional<Dictionary> getDictionary(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        List<BizDict> dictList = getDictionaries();
        var bizDicts = dictList.stream()
            .filter(bizDict -> code.equals(bizDict.getDictionary()))
            .toList();
        if (bizDicts.isEmpty()) {
            return Optional.empty();
        }
        var entries = bizDicts.stream()
            .map(this::toDictionaryEntry)
            .collect(Collectors.toList());
        return Optional.of(Dictionary.of(code, code, entries));
    }

    @Override
    public Optional<DictionaryEntry> getEntry(String dictionaryCode, String entryCode) {
        if (dictionaryCode == null || dictionaryCode.isBlank() || entryCode == null || entryCode.isBlank()) {
            return Optional.empty();
        }
        List<BizDict> dictList = getDictionaries();
        return dictList.stream()
            .filter(bizDict -> dictionaryCode.equals(bizDict.getDictionary()) && entryCode.equals(bizDict.getCode()))
            .findFirst()
            .map(this::toDictionaryEntry);
    }

    @Override
    public List<BizDict> getDictionaries() {
        @SuppressWarnings("unchecked")
        List<BizDict> allBizDicts = (List<BizDict>) CaffeineStore.getCache(SystemConstants.CACHE_BIZ_DICTIONARY);
        if (CaffeineStore.getCache(SystemConstants.CACHE_BIZ_DICTIONARY) == null) {
            synchronized (SystemConstants.CACHE_BIZ_DICTIONARY){
                if(CaffeineStore.getCache(SystemConstants.CACHE_BIZ_DICTIONARY) == null){
                    allBizDicts = bizDictRepository.findAll().stream()
                        .filter(bizDict -> bizDict.getStatus() == BizDictStatus.ENABLED).toList();
                    CaffeineStore.setCache(SystemConstants.CACHE_BIZ_DICTIONARY, allBizDicts);
                }
            }
        }
        return allBizDicts;
    }

    private DictionaryEntry toDictionaryEntry(BizDict bizDict) {
        return DictionaryEntry.builder()
            .code(bizDict.getCode())
            .label(bizDict.getLabel())
            .description(bizDict.getDescription())
            .extension(bizDict.getExtension())
            .build();
    }
}
